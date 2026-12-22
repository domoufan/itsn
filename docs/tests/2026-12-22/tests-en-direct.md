# Tests en direct sur la production (https://itsn.onrender.com), 22/12/2026, 00:05–00:30 UTC

Version en service : commit ecf4a07 (API et interface). Navigateur intégré de l'application Claude, piloté par l'assistant ;
mots de passe saisis par l'étudiant lui-même dans la fiche de connexion (l'assistant ne saisit pas de mot de passe).

| Profil | Vérification | Résultat |
|---|---|---|
| Administrateur (Awa Ndiaye) | Connexion avec le mot de passe changé le 21/12 | Réussie |
| Administrateur | Tableau de bord (8 ouverts : P1 1, P2 1, P3 2, P4 4 ; charge des techniciens ; « À traiter en priorité ») | Affiché ; défaut AN-12 constaté (taux SLA à 100 % sans ticket résolu) |
| Administrateur | Liste des tickets (8), recherche « serveur » (1 résultat, INC-2026-00019), fiche du ticket (SLA, actions, onglets) | Conforme |
| Administrateur | Propositions IA : « IA désactivée — simulation locale » (pas de clé Anthropic sur la production) | Constat, conforme à la configuration |
| Administrateur | Planning (semaine 21–28/12, vide) ; Administration (14 comptes actifs) | Conforme |
| Administrateur | Déconnexion | Réussie |
| Responsable (Moussa Diop) | Menu sans Administration ; /admin saisi dans la barre d'adresse renvoie vers /tickets | Conforme |
| Responsable | Triage IA sur INC-2026-00022 : proposition PENDING (repli heuristique, 197 ms, 0 USD), ticket non modifié | Conforme |
| Responsable | Rejet avec commentaire ; fiche : « revu par Moussa Diop » ; défaut AN-13 constaté (état « REJECTED » non traduit, commentaire de revue non affiché) | Conforme sauf AN-13 |
| Technicien (Ibrahima Sarr) | Menu sans Propositions IA ni Administration ; /ai et /admin renvoient vers /tickets ; filtre « Mes tickets » présent | Conforme |
| Demandeur (Demandeur Démo) | Liste limitée à son ticket (REQ-2026-00021) ; menu Tickets et Base de connaissances ; /dashboard et /planning renvoient vers /tickets ; fiche INC-2026-00019 d'un autre demandeur : « Accès refusé » | Conforme |
| Demandeur | Création de INC-2026-00023 : référence consécutive, priorité P3 (impact 2 × urgence 2), échéances P3 (4 h / 24 h), pas de case « note interne » ni de bouton Triage IA | Conforme |
| Demandeur | Annulation de INC-2026-00023 : POST /api/tickets/23/status -> 200, état « Annulé » après rechargement ; défaut AN-14 constaté (échéances SLA encore affichées en compte à rebours sur le ticket annulé) | Conforme sauf AN-14 |

Corrections : 17803fb (AN-12), bff839f (AN-13), 6690333 (AN-14 et bouton « Retour » au lieu d'un second « Annuler » dans la confirmation).

## Livraison et vérification des corrections

- CD 50936339037 (commit 6690333), production approuvée par l'étudiant ; smoke test :
  GET https://itsn-api.onrender.com/actuator/info -> {"app":{"name":"ITSN","version":"production","commit":"6690333c4f05cd5cddd6ae3674fbc8578a0b39c3"}}  (22/12/2026 00:47:43 UTC)
  OK : santé UP, version 6690333, authentification exigée
- Nouvelle étape de la CD exécutée pour la première fois : avertissement « Secret RENDER_DEPLOY_HOOK_FRONTEND absent : interface non redéployée » (comportement prévu sans le secret).
- Interface redéployée par l'assistant via l'API Render : dep-dckshevlot8c73cfoogg, commit 6690333, 00:47:55 -> 00:48:17 UTC, live.
- Vérifications en ligne : AN-14 (INC-2026-00023, profil demandeur : « sans objet (ticket annulé) ») ; AN-12 (tableau de bord, profil responsable : « — » et « aucun ticket résolu ») ; AN-13 (INC-2026-00022 : « Rejetée » et commentaire de revue affiché).
