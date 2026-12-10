# Tests en jeu

Ce que Lyphmeno doit vérifier lui-même, une section par fonctionnalité, **sur les deux loaders** (`./gradlew :fabric:runClient`, `./gradlew :neoforge:runClient`) : ce qu'on doit voir, ce qui est attendu pour l'instant (limites connues).

## Mise en place (2026-12-10)
Lancer `./gradlew :fabric:runClient` puis `./gradlew :neoforge:runClient`.
- Le jeu démarre sans erreur et LyphCore apparaît dans la liste des mods (NeoForge : « Mods » sur l'écran titre ; Fabric : seulement si Mod Menu est installé, sinon chercher `LyphCore loaded` dans le journal).
- Attendu pour l'instant : rien d'autre. Le bouton « Lyph » arrive à l'étape 4.
