# Ce qu'il reste à faire

Vue courte. Le détail est dans [ROADMAP.md](ROADMAP.md), le comportement attendu dans [SPEC.md](SPEC.md). **À mettre à jour à chaque fin de tâche.**

_Dernière mise à jour : 2026-12-10._

## Priorités
1. **Lyphmeno : créer le jeton `MAVEN_TOKEN`** (bloque l'étape 5) : jeton « fine-grained » de Lyphmeno, propriétaire `Lyphmods`, accès au seul dépôt `Lyphmods/maven`, permission « Contents : Read and write » ; à ajouter comme secret `MAVEN_TOKEN` dans LyphCore (Settings → Secrets and variables → Actions). Puis pousser le tag `v0.1.0`.
2. Vérification en jeu des étapes 0, 2 et 4 (IN_GAME_TESTING.md).
3. Étape 5 : doc d'intégration dans API.md, migration de LyphSleepingBag et LyphBackpack.

## À vérifier en jeu (Lyphmeno)
- Le mod se charge sur Fabric et sur NeoForge (IN_GAME_TESTING.md, « Mise en place »).
- Bouton, gestionnaire, option client, fichier (IN_GAME_TESTING.md, « Gestionnaire et options »).
- Options serveur : avec le premier mod qui en déclare (LyphEssentials).

## À décider (Lyphmeno)
_(Rien.)_

## Plus tard
- Entrée depuis Mod Menu sur Fabric.
- Icône définitive du bouton.
- Page Modrinth de LyphCore (installable seule).
