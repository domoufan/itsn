package sn.senetech.itsn.it;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import sn.senetech.itsn.domain.Ticket;
import sn.senetech.itsn.notification.NotificationService;
import sn.senetech.itsn.ticket.SlaMonitorJob;

import java.net.http.HttpResponse;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests ajoutés après la prélecture (réserve R05) : critères d'acceptation P1 qui n'étaient exercés par aucun test.
 * TI-14 désactivation d'un compte (EF-01), TI-15 unicité de la référence en création simultanée (EF-02),
 * TI-16 tâche périodique de détection des dépassements et notification du technicien (EF-05, EF-17),
 * TI-17 bascule sur le repli quand le budget journalier est atteint (ENF-07),
 * TI-18 journal d'audit : affectation et décision sur une proposition de l'IA (ENF-06).
 *
 * L'agent IA est déclaré « activé » avec une clé factice : si le garde-fou de budget ne jouait pas son rôle,
 * l'agent distant serait appelé, l'appel échouerait faute de réseau et la proposition serait en échec (FAILED).
 */
@TestPropertySource(properties = {"itsn.ai.enabled=true", "itsn.ai.api-key=sk-test-factice", "itsn.ai.daily-budget-usd=1.00"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ComplementsIT extends ApiTestSupport {

    @Autowired JdbcTemplate jdbc;
    @Autowired SlaMonitorJob slaJob;
    @MockitoSpyBean NotificationService notifications;

    private Map<String, Object> ticket(String title) {
        return Map.of("type", "INCIDENT", "title", title,
            "description", "Description suffisamment détaillée pour le test d'intégration.", "impact", 2, "urgency", 2);
    }

    @Test @Order(1)
    @DisplayName("TI-14 Un compte désactivé par l'administrateur ne peut plus se connecter (401), l'historique est conservé")
    void deactivatedAccountCannotLogin() {
        HttpResponse<String> created = post("/api/tickets", ticket("Ticket d'un compte bientôt désactivé"), login("other@test.example"));
        assertThat(created.statusCode()).isEqualTo(201);

        HttpResponse<String> del = delete("/api/users/" + otherRequester.getId(), login("admin@test.example"));
        assertThat(del.statusCode()).isBetween(200, 204);

        HttpResponse<String> r = post("/api/auth/login", Map.of("email", "other@test.example", "password", PASSWORD), null);
        assertThat(r.statusCode()).isEqualTo(401);
        Integer kept = jdbc.queryForObject("select count(*) from tickets where requester_id = ?", Integer.class, otherRequester.getId());
        assertThat(kept).isEqualTo(1);
        Integer audited = jdbc.queryForObject("select count(*) from audit_log where action = 'USER_DEACTIVATED' and target_id = ?", Integer.class, otherRequester.getId());
        assertThat(audited).isEqualTo(1);
    }

    @Test @Order(2)
    @DisplayName("TI-15 Vingt créations simultanées produisent vingt références distinctes et consécutives")
    void concurrentCreationsHaveUniqueReferences() throws Exception {
        String token = login("user@test.example");
        int n = 20;
        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<HttpResponse<String>>> futures = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int k = i;
            futures.add(pool.submit(() -> { start.await(); return post("/api/tickets", ticket("Création simultanée n° " + k), token); }));
        }
        start.countDown();
        Set<String> refs = new HashSet<>();
        for (Future<HttpResponse<String>> f : futures) {
            HttpResponse<String> r = f.get(60, TimeUnit.SECONDS);
            assertThat(r.statusCode()).isEqualTo(201);
            refs.add(field(r, "reference"));
        }
        pool.shutdown();
        assertThat(refs).hasSize(n);
        List<Integer> numbers = refs.stream().map(s -> Integer.parseInt(s.substring(s.lastIndexOf('-') + 1))).sorted().toList();
        assertThat(numbers.get(n - 1) - numbers.get(0)).isEqualTo(n - 1); // aucun trou ni doublon dans la séquence
    }

    @Test @Order(3)
    @DisplayName("TI-16 La tâche périodique marque le dépassement SLA et notifie le technicien affecté, une seule fois")
    void slaMonitorFlagsBreachAndNotifiesAssignee() {
        String manager = login("manager@test.example");
        long id = id(post("/api/tickets", ticket("Ticket dont le délai de réponse est dépassé"), login("user@test.example")));
        assertThat(post("/api/tickets/" + id + "/assign", Map.of("assigneeId", tech.getId()), manager).statusCode()).isEqualTo(200);
        jdbc.update("update tickets set response_due_at = now() - interval '1 hour' where id = ?", id);
        clearInvocations(notifications);

        int detected = slaJob.checkBreaches();

        assertThat(detected).isGreaterThanOrEqualTo(1);
        Boolean flagged = jdbc.queryForObject("select sla_response_breached from tickets where id = ?", Boolean.class, id);
        assertThat(flagged).isTrue();
        verify(notifications).slaBreached(argThat((Ticket t) -> t.getId() == id && t.getAssignee().getId().equals(tech.getId())), eq("réponse"));
        assertThat(get("/api/tickets/" + id, manager).body()).contains("\"slaResponseBreached\":true");

        clearInvocations(notifications);
        slaJob.checkBreaches(); // second passage : pas de nouvelle alerte pour le même dépassement
        verify(notifications, never()).slaBreached(argThat((Ticket t) -> t.getId() == id), any());
    }

    @Test @Order(4)
    @DisplayName("TI-17 Budget IA journalier atteint : l'agent distant n'est pas appelé, le repli heuristique répond")
    void budgetReachedFallsBackToHeuristic() {
        String manager = login("manager@test.example");
        long spent = id(post("/api/tickets", ticket("Ticket ayant déjà consommé le budget"), login("user@test.example")));
        jdbc.update("insert into ai_suggestions (ticket_id, status, model, estimated_cost_usd, created_at) values (?, 'REJECTED', 'anthropic:test', 1.00, now())", spent);

        HttpResponse<String> status = get("/api/ai/status", manager);
        assertThat(json.readTree(status.body()).path("enabled").asBoolean()).isTrue();
        assertThat(json.readTree(status.body()).path("fallbackActive").asBoolean()).isTrue();

        long id = id(post("/api/tickets", ticket("Imprimante du guichet en panne"), login("user@test.example")));
        HttpResponse<String> s = post("/api/ai/tickets/" + id + "/triage", Map.of(), manager);
        assertThat(s.statusCode()).isEqualTo(201);
        assertThat(field(s, "status")).isEqualTo("PENDING");
        assertThat(field(s, "model")).isEqualTo("heuristic");
    }

    @Test @Order(5)
    @DisplayName("TI-18 Le journal d'audit trace l'affectation et la décision humaine sur une proposition de l'IA")
    void auditTracesAssignmentAndAiDecision() {
        String manager = login("manager@test.example");
        long id = id(post("/api/tickets", ticket("Poste bloqué au démarrage"), login("user@test.example")));
        assertThat(post("/api/tickets/" + id + "/assign", Map.of("assigneeId", tech2.getId()), manager).statusCode()).isEqualTo(200);
        long suggestion = id(post("/api/ai/tickets/" + id + "/triage?fallback=true", Map.of(), manager));
        assertThat(post("/api/ai/suggestions/" + suggestion + "/review", Map.of("decision", "REJECT", "comment", "Affectation déjà faite"), manager).statusCode()).isEqualTo(200);

        List<Map<String, Object>> rows = jdbc.queryForList(
            "select action, actor_id, details from audit_log where (target_type = 'TICKET' and target_id = ?) or (target_type = 'AI_SUGGESTION' and target_id = ?) order by id", id, suggestion);
        assertThat(rows).extracting(r -> r.get("action")).contains("TICKET_ASSIGNED", "AI_TRIAGE_RUN", "AI_SUGGESTION_REVIEWED");
        assertThat(rows).allSatisfy(r -> assertThat(((Number) r.get("actor_id")).longValue()).isEqualTo(manager().getId()));
        assertThat(rows).anySatisfy(r -> assertThat(String.valueOf(r.get("details"))).contains("assignee=" + tech2.getId()));
        assertThat(rows).anySatisfy(r -> assertThat(String.valueOf(r.get("details"))).contains("decision=REJECT"));
    }

    private sn.senetech.itsn.domain.User manager() { return manager; }
}
