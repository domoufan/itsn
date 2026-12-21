# TD-03 rejoué sur Neon — restauration à un instant donné (21/12/2026)

Principe : une modification réelle et datée a été faite sur la base de préproduction (branche Neon `staging`) le 20/12/2026 vers 23:58 UTC : le condensat du mot de passe des 14 comptes de démonstration a été remplacé (réserve R08). On restaure la base **à un instant antérieur** (23:45 UTC) en créant une branche Neon depuis cet instant (restauration à un instant donné, « point-in-time restore »), puis on compare.

| Élément | Branche restaurée `td03-restauration-20261220` (état à 23:45 UTC) | Branche `staging` actuelle |
|---|---|---|
| Lecture | 21/12/2026 00:13:11 UTC | 21/12/2026 00:13:17 UTC |
| Tickets | 226 | 226 |
| Propositions de l'IA | 203 | 203 |
| Comptes | 14 | 14 |
| Comptes portant le nouveau mot de passe | **0** | **14** |
| Dernière entrée du journal d'audit | 14/11/2026 16:10:42 UTC | 14/11/2026 16:10:42 UTC |

Branche créée le 21/12/2026 à 00:13:03 UTC depuis la position WAL `0/1D24060` de `staging` ; prête en quelques secondes.

Résultat : la base restaurée reproduit exactement l'état antérieur à la modification (données identiques, mots de passe d'avant le changement), sans toucher à la base en service. La procédure du guide de déploiement (créer une branche depuis un instant, vérifier, puis basculer l'application ou réinjecter les lignes utiles) est donc validée sur l'hébergeur réel. Aucune donnée n'a été supprimée pour ce test.

Limite : la fenêtre de restauration de l'offre gratuite de Neon est limitée dans le temps ; au-delà, seule une sauvegarde `pg_dump` (TD-03 du 13/11/2026, en local) permet de revenir en arrière.
