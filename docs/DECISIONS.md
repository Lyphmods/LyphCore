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

## Ouvert
_(Rien.)_
