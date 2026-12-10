# Architecture

Organisation multiloader (handbook, ENGINEERING.md).

```
build-logic/   plugins Gradle partagés : lyph-common, lyph-loader
common/        Minecraft vanilla (NeoForm), aucun import de loader
  core/        Java pur (aucun import Minecraft ni loader), testé par JUnit
  client/      code client uniquement (rendu, entrées)
  compat/      adaptations à d'autres mods, chargées seulement s'ils sont présents
fabric/        point d'entrée et code propre à Fabric
neoforge/      point d'entrée et code propre à NeoForge
```

_(Décrire chaque package et chaque classe importante au fur et à mesure : une ligne, sa responsabilité.)_
