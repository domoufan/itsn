# Historique des sept exécutions CI du 14/11/2026 (relevé du 21/12/2026 par l'API GitHub)

Source : `GET /repos/domoufan/itsn/actions/runs/{id}/jobs` (travail et étape en échec) et journaux des travaux en échec.

| # | Exécution | Commit | Début (UTC) | Durée | Travail et étape en échec | Nature | Cause relevée dans le journal | Correction |
|---|---|---|---|---|---|---|---|---|
| 1 | 43594017151 | 612bb37 | 12:16:47 | 1 min 32 s | Sécurité — « Set up job » | Erreur d'outil | Action `aquasecurity/trivy-action@0.28.0` introuvable | — |
| 2 | 43596390529 | 6ee0c8b | 12:45:43 | 1 min 6 s | Sécurité — « Set up job » | Erreur d'outil | Même cause | `9830ecc` : action épinglée sur `v0.36.0` |
| 3 | 43596542610 | 9830ecc | 12:47:35 | 1 min 0 s | Sécurité — analyse du dépôt | Blocage de sécurité | CVE-2026-54291 (HIGH) dans `org.postgresql:postgresql` 42.7.11, corrigée en 42.7.12 ; DS-0002 (HIGH) : Dockerfile frontend sans utilisateur non privilégié | `037b3ff` : pilote 42.7.12, image `nginx-unprivileged` |
| 4 | 43596863096 | 037b3ff | 12:51:35 | 1 min 35 s | Sécurité — analyse du dépôt | Blocage de sécurité | DS-0002 (HIGH) toujours levé : l'image de base non privilégiée ne suffit pas, Trivy exige une instruction `USER` | `8d92268` : `USER nginx` |
| 5 | 43597091060 | 8d92268 | 12:54:28 | 3 min 46 s | Images Docker — image frontend | Erreur de construction | `failed to process "l'image": unexpected end of statement while looking for matching single-quote` (apostrophe dans un commentaire en fin de ligne `USER`) | `16552a6` : commentaire sur sa propre ligne |
| 6 | 43597425188 | 16552a6 | 12:58:47 | 4 min 4 s | Images Docker — analyse de l'image backend publiée | Blocage de sécurité | 7 vulnérabilités CRITICAL : Tomcat 11.0.22 (CVE-2026-55276, CVE-2026-65182, CVE-2026-65637, CVE-2026-65905, CVE-2026-68525) et Spring Web MVC 7.0.8 (CVE-2026-47884, CVE-2026-47890) | `050dd2c` : Spring Boot 4.0.9, Tomcat 11.0.29 |
| 7 | 43598035285 | 050dd2c | 13:05:55 | 4 min 36 s | — | Réussite | Les quatre travaux réussis ; images `ghcr.io/domoufan/itsn-backend:050dd2c` et `itsn-frontend:050dd2c` publiées | — |

Bilan : 2 erreurs d'outil, 1 erreur de construction, 3 exécutions bloquées par l'analyse de sécurité (un pilote vulnérable, une image sans utilisateur non privilégié signalée deux fois, sept vulnérabilités critiques dans l'image), 1 réussite.
