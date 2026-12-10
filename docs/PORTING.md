# Portage vers une nouvelle version de Minecraft

## Procédure
1. Mettre à jour `gradle.properties` : Minecraft, NeoForm, Fabric (https://fabricmc.net/develop) et NeoForge (https://projects.neoforged.net/neoforged/neoforge).
2. `./gradlew build` : corriger, `common` d'abord puis chaque loader, les erreurs de compilation en suivant l'inventaire ci-dessous.
3. Vérifier chaque mixin dans les nouvelles sources : la cible existe-t-elle encore, au même endroit ?
4. Repasser la liste de `IN_GAME_TESTING.md` sur les deux loaders et les mods cibles de `COMPATIBILITY.md`.
5. Noter dans `DECISIONS.md` ce qui a changé.

## Inventaire des points de contact avec Minecraft
| Classe ou méthode | Module | Utilisée par | Pourquoi |
|---|---|---|---|
