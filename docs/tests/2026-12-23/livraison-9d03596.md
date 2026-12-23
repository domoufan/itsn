# Livraison du 23/12/2026 : commits b2487eb et 9d03596

- b2487eb (historique des tickets traduit, AN-15) : CI 51452351804 en échec au job « Images Docker », analyse Trivy de l'image backend :
  org.springframework.boot:spring-boot-security (app.jar) | CVE-2026-59414 | CRITICAL | installée 4.0.9 | corrigée 4.0.10, 4.1.3 |
  « Possible authorization bypass due to mismatched path normalization ». CD 51453164904 sautée (aucune livraison).
- 9d03596 : Spring Boot 4.0.9 -> 4.0.10 (backend/pom.xml) ; 46 tests backend réussis en local ; CI 51456108940 réussie (Trivy sans vulnérabilité critique).
- CD 51457026752 : préproduction déployée et vérifiée ; production approuvée par domoufan (étudiant) ; smoke test :
  GET https://itsn-api.onrender.com/actuator/info -> {"app":{"name":"ITSN","version":"production","commit":"9d035960f5218ae1cad789b078ae8ba67a4d2425"}}  (23/12/2026 23:00:27 UTC)
  OK : santé UP, version 9d03596, authentification exigée
- Interface redéployée par l'assistant via l'API Render au commit 9d03596 (dep-dcm555ivcj2c73en86s0), le secret RENDER_DEPLOY_HOOK_FRONTEND n'étant pas enregistré.
- Exposition : la version 4.0.9 a été en service en production du 14/11/2026 au 23/12/2026 ; la vulnérabilité n'était pas connue de l'analyse lors des exécutions CI précédentes (la dernière réussie, 6690333, date du 22/12/2026).
