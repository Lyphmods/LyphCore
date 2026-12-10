# Feuille de route

Chaque étape se termine par une CI verte sur les deux loaders et, quand il y a quelque chose à voir, une vérification en jeu par Lyphmeno (IN_GAME_TESTING.md). Comportement attendu : [SPEC.md](SPEC.md).

## Étape en cours : 0. Mise en place
- [x] Docs de départ et spécification (2026-12-10)
- [x] Dépôt multiloader (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3, CI verte et serveur démarré sur les deux loaders (2026-12-10)
- [ ] Réponses aux questions ouvertes de la spécification
- [ ] Vérification en jeu : le mod se charge sur les deux loaders

## Étapes suivantes
1. ✅ code et tests (2026-12-10) — **Modèle de configuration** (Java pur, `core`) : types d'options, sortes, validation, lecture et écriture des fichiers TOML, règle « qui peut changer quoi ». Tests JUnit. API publique (`api`) et API.md.
2. **Fichiers et cycle de vie** : chargement au démarrage, options serveur par monde, sauvegarde, sur les deux loaders.
3. **Synchronisation** : envoi des options serveur à la connexion et à chaque changement, demande de changement vérifiée par le serveur.
4. **Le gestionnaire** : bouton dans le menu Échap, liste des mods, écran d'options (client, serveur grisé selon la permission, démarrage), entrée depuis la liste des mods du loader.
5. **Distribution** : publication du jar pour que les autres mods l'embarquent (question ouverte 4 de la SPEC), puis migration de LyphSleepingBag et LyphBackpack.

## Dette technique
_(Aucune pour l'instant.)_
