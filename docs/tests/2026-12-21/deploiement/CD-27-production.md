# Mise en production du 21/12/2026 — exécution CD 50746088823 (CD #27), commit ecf4a07

- Préproduction déployée automatiquement après la CI 25 (réussie) ; smoke test :
  GET https://itsn-api-staging.onrender.com/actuator/info -> {"app":{"name":"ITSN","version":"staging","commit":"ecf4a07ec7cef68cf6f119b04c69f3864676ef73"}}  (21/12/2026 06:54:18 UTC)
  GET https://itsn-api-staging.onrender.com/actuator/health -> {"groups":["liveness","readiness"],"status":"UP"}
- Exécutions CD #23 à #26 (commits a641884, f7b6d60, b9ab64e, c56f46c) annulées le 21/12/2026 vers 06:50 UTC par l'assistant, pour qu'une version plus ancienne ne puisse pas être promue.
- Approbation de l'environnement production : domoufan (étudiant), depuis son navigateur, 21/12/2026 ; tâche de promotion démarrée 23:12:52 UTC, terminée 23:17:08 UTC (succès).
- Smoke test de production :
  GET https://itsn-api.onrender.com/actuator/info -> {"app":{"name":"ITSN","version":"production","commit":"ecf4a07ec7cef68cf6f119b04c69f3864676ef73"}}  (21/12/2026 23:17:02 UTC)
  GET https://itsn-api.onrender.com/actuator/health -> {"groups":["liveness","readiness"],"status":"UP"}
  OK : santé UP, version ecf4a07, authentification exigée

## Site statique (interface)

- Constat (23:20 UTC) : https://itsn.onrender.com affichait encore les raccourcis de démonstration et l'ancien mot de passe. Le site statique n'avait qu'un déploiement, le 14/11/2026 (commit f561b63, déclenchement manuel) : la CD ne le déploie pas, et son déploiement automatique sur commit ne s'est jamais déclenché.
- Déploiement déclenché par l'assistant via l'API Render : dep-dckr94l9fdbs73at91d0, commit ecf4a07, 23:21:54 -> 23:22:15 UTC, état live.
- Vérification (navigateur, 23:24 UTC) : page /login sans raccourcis ni mot de passe ; aucun fichier JavaScript servi ne contient l'ancien mot de passe.
- Vérification depuis la page publique (même session) : POST /api/auth/login avec l'ancien mot de passe de démonstration -> 401 en production et en préproduction ; GET /api/tickets sans jeton -> 401 sur les deux.
