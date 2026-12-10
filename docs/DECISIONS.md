# Décisions

Une entrée par décision : date, titre, ce qui est décidé, pourquoi, ce qui a été écarté. Ce qui est décidé ici ne change pas sans accord explicite de Lyphmeno. Les décisions communes à tous les mods sont dans Lyphmods/handbook (pour LyphCore : BRAND.md, décision du 2026-12-10).

## 2026-12-10 — Bibliothèque embarquée, rôle limité
Décision de Lyphmeno (handbook, BRAND.md) : LyphCore porte la configuration, le gestionnaire du menu Échap et la synchronisation, rien d'autre ; chaque mod Lyph l'embarque en jar-in-jar. Pourquoi : un seul menu pour tous les mods Lyph, même installés seuls, sans dépendance à télécharger à part. Écarté : mettre le gestionnaire dans LyphEssentials (il n'existerait pas pour un joueur qui n'installe que LyphBackpack) ; une bibliothèque à installer à part (erreur « dépendance manquante »).

## 2026-12-10 — Fabric + NeoForge, Minecraft 26.3, Java 25
Règles communes Lyph (handbook, ENGINEERING.md) : deux loaders dès le départ, organisation multiloader. Mêmes versions que LyphSleepingBag (2026-12-09), la dernière disponible sur les deux loaders.

## 2026-12-10 — Package `io.github.lyphmods.core.core`
Le nommage Lyph donne le package racine `io.github.lyphmods.core` (BRAND.md) et la règle multiloader veut un sous-package `core` en Java pur (ENGINEERING.md). On garde les deux tels quels plutôt que d'inventer une exception : `CoreIsolationTest` et les habitudes des agents restent les mêmes que dans les autres mods.

## 2026-12-10 — Bouton « Lyph », opérateurs, licence
Réponses de Lyphmeno aux questions de SPEC.md : petit bouton carré à gauche d'« Options », placé à partir de ce bouton et avec des places de secours (SPEC.md §3) ; sur un serveur, seuls les opérateurs changent les options serveur (niveau 2 ou plus, qui suit `op-permission-level`) ; licence All Rights Reserved pour l'instant, comme les autres mods Lyph.

## 2026-12-10 — Options serveur par monde, distribution par Lyphmods/maven
- Options serveur rangées dans la sauvegarde du monde : sur un serveur dédié c'est un réglage par serveur, en solo un par monde. Proposition acceptée par Lyphmeno (« mieux par serveur » : c'est le cas).
- Les autres mods récupèrent LyphCore par le dépôt Maven public `Lyphmods/maven`, créé par Lyphmeno le 2026-12-10 (règle commune : handbook, ENGINEERING.md). Écarté : copie dans `libs/` de chaque mod, GitHub Packages, Modrinth Maven (demande d'abord la page Modrinth).

## 2026-12-10 — Place du bouton : au bout de la rangée d'icônes du menu Échap
En codant, il est apparu que le menu Échap de 26.3 a déjà une rangée de petites icônes carrées (signalement de bug ; NeoForge y met son icône « Mods »). Le bouton Lyph, validé « petit bouton carré à gauche d'Options », s'y place en premier choix : c'est le même type de bouton, et l'endroit où un joueur de 26.3 cherche ce genre d'icône. « À gauche d'Options » reste le deuxième choix, le coin en haut à gauche le troisième. À changer si Lyphmeno préfère l'ordre d'origine (une ligne dans `PauseButton.spots`).

## 2026-12-10 — Fichiers serveur dans `<monde>/lyph/`
NeoForge 26.3 a renommé son propre dossier par monde (`serverconfig` → `syncedconfig`) ; LyphCore utilise son propre dossier `lyph/` pour ne dépendre d'aucun des deux et rester identique sur Fabric.

## 2026-12-10 — Un seul chemin pour changer une option serveur
Même en solo, un changement d'option serveur passe par un paquet vers le serveur (intégré), qui vérifie la permission, enregistre et renvoie les valeurs à tous. Un seul chemin à tester, et la règle « le serveur vérifie toujours » n'a pas d'exception.

## 2026-12-10 — Curseurs appliqués après le dernier mouvement
Un curseur ne change l'option que 8 ticks après le dernier mouvement (ou à la fermeture de l'écran) : sinon, glisser enverrait un paquet et réécrirait le fichier à chaque cran.

## 2026-12-10 — Publier en montant la version sur `main`
Décision de Lyphmeno : une version est publiée dans Lyphmods/maven dès qu'elle arrive sur `main` sans y être déjà (`publish.yml`), et la CI pose le tag `v<version>`. Sortir une version = monter `version` dans `gradle.properties`. Pourquoi : une session cloud ne peut pas pousser de tag. Chaque publication reste visible (commit dans Lyphmods/maven, tag dans LyphCore). Écarté : un tag créé à la main par Lyphmeno à chaque version.

## Ouvert
_(Rien.)_
