<<<pagebreak>>>
# Partie 2 — Pilotage et conception de la solution

<<<pagebreak>>>
# Chapitre 3 — Gestion du projet et choix méthodologique

## Distinction entre méthode d'analyse et mode de gestion du projet

Il convient de distinguer deux choses souvent confondues : la **méthode de collecte et d'analyse des données**, qui répond à la question « comment savons-nous ce que le système doit faire ? » (chapitre 2 : analyse documentaire, scénarios d'étude de cas, contraintes du canevas), et le **mode de gestion du projet**, qui répond à la question « comment organisons-nous le travail pour le livrer dans le délai imparti ? ». Ce chapitre traite de la seconde.

## Comparaison des démarches et justification du choix

Le projet présente trois caractéristiques déterminantes : un délai court et non négociable (dépôt pour prélecture le 27 novembre 2026, dépôt final le 11 décembre, soutenance entre le 16 et le 28 décembre), une équipe réduite à une personne et un périmètre connu dès le départ mais dont certains éléments (agent IA, déploiement cloud) comportent une incertitude technique. Quatre démarches ont été comparées.

Tableau : Comparaison des démarches de gestion de projet

| Démarche | Principe | Atouts pour ce projet | Limites pour ce projet |
|---|---|---|---|
| Cycle en cascade | Phases séquentielles : analyse, conception, réalisation, tests, livraison | Documentation naturellement alignée sur le plan du mémoire | Aucun retour avant la fin ; incompatible avec l'incertitude technique de l'agent IA et du cloud ; risque de n'avoir rien de démontrable le 27 novembre |
| Cycle en V | Cascade avec mise en correspondance de chaque phase de conception et d'un niveau de test | Traçabilité exigences → tests explicite, attendue par le canevas | Même rigidité que la cascade ; conçu pour des projets longs et des équipes nombreuses |
| Scrum | Itérations courtes (sprints) produisant un incrément utilisable, backlog priorisé, revue et rétrospective | Incrément démontrable à chaque itération ; priorisation continue ; absorption des imprévus | Rôles et cérémonies dimensionnés pour une équipe de trois à neuf personnes ; formalisme excessif pour une très petite équipe |
| Kanban | Flux continu, limitation du travail en cours, tableau visuel | Très léger ; adapté à une personne | Pas de cadence ni de jalon intermédiaire : risque de dérive sans revue régulière |

Le choix s'est porté sur une **démarche itérative et incrémentale inspirée de Scrum, adaptée à une très petite équipe**, combinée à la traçabilité exigences → composants → tests empruntée au cycle en V. Concrètement : un backlog unique constitué des exigences du chapitre 2, priorisées ; un découpage en sept itérations (numérotées de 0 à 6), chacune devant se terminer par un incrément exécutable ; un journal de projet qui consigne ce qui a été fait et décidé (annexe B). Les cérémonies de Scrum (planification, revue, rétrospective) n'ont pas été tenues comme des réunions : la seule revue externe est la prélecture, et le planning réalisé (plus loin dans ce chapitre) montre que les itérations prévues ont en pratique été très resserrées. Cette adaptation reste dans l'esprit du Guide Scrum (Schwaber et Sutherland, 2020), qui se présente comme un cadre volontairement incomplet, à ajuster selon le contexte.

## Rôles et répartition des tâches

Tableau : Rôles dans le projet

| Rôle | Titulaire | Responsabilités |
|---|---|---|
| Propriétaire du produit (Product Owner) | Mouhamed Diop | Priorisation du backlog, arbitrage du périmètre, acceptation des incréments |
| Équipe de réalisation | Mouhamed Diop | Conception, développement, tests, intégration, documentation |
| Encadreur | M. Birane Baila Wane | Direction du mémoire ; avis sur le document (la prélecture du 17/12/2026 en est la trace écrite) |
| Assistant IA (Claude, Anthropic) | Outil | Production de la plus grande partie du code, des tests, des diagrammes et de la rédaction, sur instructions de l'étudiant ; répartition détaillée en section 6.6 et en annexes A et B |


## Outils de suivi et gestion des versions

- **Gestion des versions** : Git, dépôt public hébergé sur GitHub. Le travail étant individuel et mené avec un assistant, toutes les modifications ont été envoyées directement sur la branche `main`, sans branche de fonctionnalité ni pull request ; la protection vient de la CI, qui s'exécute à chaque envoi, et de l'approbation exigée avant toute mise en production. Messages de commit normalisés (préfixes `feat`, `fix`, `test`, `docs`, `ci`) ; l'historique est reproduit en annexe H.
- **Suivi des tâches** : la liste des tâches de chaque itération a été tenue dans le journal de projet et dans la liste de tâches de l'assistant ; aucun tableau GitHub Projects ni ticket GitHub Issues n'a finalement été utilisé, contrairement à ce que prévoyait le plan initial.
- **Intégration continue** : GitHub Actions exécute les tests et l'analyse de sécurité à chaque envoi sur `main` ; un échec interdit la publication des images et la livraison (chapitre 8).
- **Documentation** : le mémoire et ses sources (Markdown, diagrammes Mermaid) sont versionnés dans le dossier `docs/` du même dépôt, ce qui assure la cohérence entre le code et le document.
- **Journal de projet** : fichier `docs/JOURNAL.md` consignant, par itération, les objectifs, le réalisé, les écarts et les décisions ; un extrait figure après le planning.

## Planification prévue et réalisée

Le planning prévisionnel a été établi le 8 novembre 2026 à partir des échéances du canevas. Il distingue cinq flux de travail menés en parallèle et trois jalons imposés.

![Planning prévisionnel du projet et jalons imposés par le canevas (diagramme produit avec l'assistant d'IA, source Mermaid versionnée)](../diagrams/11-gantt.png)

Tableau : Planning prévu et réalisé par itération

| Itération | Période | Objectif prévu | Réalisé | Écart et explication |
|---|---|---|---|---|
| 0 – Cadrage | 8 – 10 nov. | Analyse du canevas, étude de cas, référentiel d'exigences, choix techniques, squelette du dépôt | Réalisé le 8 nov. : étude de cas, 32 exigences, architecture, squelette backend/frontend/CI | Avance : le cadrage et le socle technique ont été produits en une journée grâce à l'assistance IA ; validation de l'encadreur à obtenir |
| 1 – Cœur métier | 10 – 16 nov. | Tickets, SLA, affectation, machine à états, interventions, inventaire, sécurité, interface Angular | 10 nov. : backend compilé, 40 tests réussis, 2 anomalies corrigées ; charte graphique et refonte de l'interface ; tests de sécurité et de performance exécutés | En avance : le cœur métier était fonctionnel dès le 10 nov. ; l'effort s'est reporté sur l'interface et la qualité |
| 2 – Agent IA et qualité | 13 – 20 nov. | Agent de triage, garde-fous, repli, tests unitaires et d'intégration, évaluation sur 30 cas | 13 nov. : scénarios TM automatisés (8/8), anomalie AN-08 corrigée, évaluation en mode repli ; 14 nov. : évaluation de l'agent réel en préproduction (90 triages) | En avance d'une semaine ; la priorité (59 % exact) reste sous la cible de 60 %, piste d'amélioration consignée |
| 3 – Livraison | 17 – 24 nov. | CI/CD, images Docker, déploiement Render/Neon, smoke tests, procédure de retour arrière | 14 nov. : CI exécutée sur GitHub (7 exécutions : 3 blocages de sécurité, 2 erreurs d'outil, 1 erreur de construction, toutes corrigées), images publiées sur GHCR, Neon et Render provisionnés, trois services en ligne | En avance de dix jours : la CD a aussi été exécutée de bout en bout le 14 nov. (livraison approuvée, retour arrière TD-04) ; reste TD-01 sur machine vierge |
| 4 – Mémoire v1 | 9 – 27 nov. | Rédaction complète, figures, annexes ; dépôt pour prélecture | 14 nov. : chapitres complets ; 21 nov. : relecture de l'étudiant, charte appliquée au document, diaporama et dossier de soutenance ; 1er déc. : page de garde selon le modèle de l'école, version de 101 pages remise pour prélecture | Remise après la date prévue du 27 nov. |
| 5 – Corrections | 28 nov. – 11 déc. | Prise en compte des retours, références vérifiées, dépôt final | Rapport de prélecture reçu le 17 déc. (12 réserves) ; corrections du 20 au 21 déc. (annexe D) : 5 tests ajoutés, production sécurisée, variantes adverses, preuves de l'annexe H, réécriture de la déclaration IA | Décalé de dix jours par rapport au dépôt final prévu le 11 déc. ; la remise corrigée suit les modalités de l'établissement |
| 6 – Soutenance | 12 – 16 déc. (calendrier : 16 – 28 déc.) | Support, démonstration répétée, solution de secours | Diaporama de 15 diapositives et dossier de préparation (déroulé minuté, script de démonstration, questions probables) produits le 21 nov. | Répétitions à la charge de l'étudiant |

> **Lecture de l'écart.** Le planning prévoyait des itérations d'environ une semaine ; le réalisé est concentré sur la semaine du 8 au 14 novembre, où le cadrage, le socle technique, les tests, la CI, la CD et l'évaluation de l'agent ont été produits, l'essentiel par l'assistant d'IA (section 6.6). Le reste du calendrier a servi à la relecture, à la préparation de la soutenance et aux corrections après prélecture. Les dates du réalisé sont celles de l'historique Git (annexe H.7).

Tableau : Extrait du journal de projet (`docs/JOURNAL.md`)

| Itération | Date | Réalisé | Écarts et décisions |
|---|---|---|---|
| 0 – Cadrage | 08/11/2026 | Étude de cas, 32 exigences, architecture, code du backend, du frontend, de la CI/CD et de l'agent, 11 diagrammes, mémoire v0 | Avance due à l'assistance IA |
| 2 – Agent IA et qualité | 13/11/2026 | Script Playwright TM-01 à TM-08 (8/8), AN-08 corrigée et TI-13, 41/41, évaluation en mode repli, TD-03 en local | Interface testée par script plutôt qu'à la main |
| 3 – Livraison | 14/11/2026 | CI exécutée (sept exécutions), images GHCR, projet Neon et trois services Render, CD de bout en bout, retour arrière | Crochets et approbations par l'étudiant |
| 2 – Évaluation réelle | 14/11/2026 | 90 triages en préproduction, AN-09, AN-10 | Cible de priorité manquée de peu (59 %) |
| 5 – Corrections | 20–21/12/2026 | Réserves R01 à R12 du rapport de prélecture | Suivi en annexe D |

## Risques et mesures de réduction

Tableau : Registre des risques

| Id | Risque | Probabilité | Impact | Mesure de réduction | Suivi |
|---|---|---|---|---|---|
| R1 | Dépassement du délai de prélecture (27 nov.) | Moyenne | Élevé | Périmètre P1 traité en premier ; mémoire rédigé en parallèle du code ; version complète même si certaines sections sont marquées « à compléter » | Hebdomadaire |
| R2 | Indisponibilité ou coût imprévu de l'API d'IA | Moyenne | Moyen | Repli heuristique local ; budget journalier plafonné ; clé API facultative ; évaluation possible en mode repli | À chaque itération |
| R3 | Difficultés de déploiement cloud (offres gratuites, mise en veille, expiration) | Moyenne | Moyen | Choix de Neon pour la base (offre permanente) ; démonstration locale par docker compose comme solution de secours, présentée comme telle | Itération 3 |
| R4 | Montée de version des cadriciels (Spring Boot 4, Angular 22) | Moyenne | Moyen | Versions fixées dans `pom.xml` et `package.json` ; documentation officielle consultée ; tests automatisés détectant les régressions | Continu |
| R5 | Fuite de secret dans le dépôt | Faible | Élevé | Fichier `.env` ignoré par Git ; `.env.example` sans valeur réelle ; analyse Trivy des secrets en CI ; secrets GitHub et Render | Continu |
| R6 | Perte de données ou d'environnement de travail | Faible | Élevé | Dépôt distant poussé quotidiennement ; sauvegardes de la base de démonstration | Quotidien |
| R7 | Dépendance excessive à l'IA, compréhension insuffisante du code | Élevée (risque réalisé : l'essentiel du code et des tests a été produit et exécuté par l'assistant) | Élevé | Tests automatisés rejoués par la CI ; répartition des réalisations déclarée (section 6.6, annexes A et B) ; préparation de la soutenance sur chaque composant (fiches par module) | Continu |
| R8 | Organisation fictive jugée insuffisamment réaliste | Faible | Moyen | Scénarios issus de la documentation professionnelle ; limites explicitées ; perspective de confrontation à un terrain réel | Prélecture |

## Jalons, écarts et validations avec l'encadreur

Tableau : Échanges avec l'encadreur

| Date | Objet | Décision / remarques | Suite donnée |
|---|---|---|---|
| 01/12/2026 | Remise de la version de 101 pages pour prélecture | — | Rapport attendu |
| 17/12/2026 | Rapport de prélecture | Avis « révision ciblée recommandée » ; 2 réserves prioritaires (déclaration IA, preuves) et 10 compléments | Corrections du 20 au 21/12/2026, suivi en annexe D ; vérification ciblée de l'encadreur demandée |

Aucun autre point de validation formel n'a été consigné pendant la réalisation : le sujet, l'étude de cas fictive, la pile technique et les choix d'architecture ont été arrêtés par l'étudiant avec l'assistant, sans validation intermédiaire documentée de l'encadreur. Cette absence est une limite du pilotage.
