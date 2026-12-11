# Feuille de route

Chaque étape se termine par une CI verte sur les deux loaders et, quand il y a quelque chose à voir, une vérification en jeu par Lyphmeno (IN_GAME_TESTING.md). Comportement attendu : [SPEC.md](SPEC.md).

## Étape en cours : 0. Mise en place
- [x] Docs de départ et spécification (2026-12-10)
- [x] Dépôt multiloader (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3, CI verte et serveur démarré sur les deux loaders (2026-12-10)
- [ ] Réponses aux questions ouvertes de la spécification
- [ ] Vérification en jeu : le mod se charge sur les deux loaders

## Étapes suivantes
1. ✅ code et tests (2026-12-10) — **Modèle de configuration** (Java pur, `core`) : types d'options, sortes, validation, lecture et écriture des fichiers TOML, règle « qui peut changer quoi ». Tests JUnit. API publique (`api`) et API.md.
2. ✅ code, CI verte et serveur démarré (2026-12-10), à vérifier en jeu — **Fichiers et cycle de vie** : chargement au démarrage, options serveur par monde, sauvegarde, sur les deux loaders.
3. ✅ code, CI verte (2026-12-10), à vérifier en jeu avec le premier mod qui déclare des options serveur — **Synchronisation** : envoi des options serveur à la connexion et à chaque changement, demande de changement vérifiée par le serveur.
4. ✅ code, CI verte (2026-12-10), à vérifier en jeu — **Le gestionnaire** : bouton dans le menu Échap, liste des mods, écran d'options (client, serveur grisé selon la permission, démarrage), entrée depuis la liste des mods de NeoForge.
5. **Distribution** — publication automatique dans `Lyphmods/maven` (`publish.yml` : à chaque push sur `main` dont la version n'est pas encore publiée, puis tag `v<version>` posé par la CI), jeton `MAVEN_TOKEN` en place. ✅ Version 0.1.0 publiée et doc d'intégration dans API.md (2026-12-11). Reste : migration de LyphSleepingBag et LyphBackpack.

## Dette technique
- Icône du bouton provisoire (dessinée par code) : à refaire avec la direction artistique (handbook, STYLE.md).
- Pas d'entrée depuis Mod Menu sur Fabric (demande une dépendance de compilation vers Mod Menu, dans `compat/`).
