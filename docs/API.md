# API publique de LyphCore

Ce qu'un autre mod Lyph utilise pour déclarer sa configuration. Seul le package `io.github.lyphmods.core.api` est un contrat ; le reste peut changer librement.

**Règle** : LyphCore est embarqué dans chaque mod Lyph et le loader garde la copie la plus récente. Cette API ne fait donc **qu'ajouter** d'une version à l'autre. Retirer ou changer une signature publique est un changement cassant (`!`, `BREAKING CHANGE`, version majeure, entrée dans DECISIONS.md), à éviter.

## Déclarer et enregistrer
Dans le module `common` du mod, une classe de configuration :

```java
public final class EssentialsConfig {
	private static final LyphConfig.Builder BUILDER = LyphConfig.builder("lyph_essentials");

	public static final ConfigOption<Boolean> GRAVE = BUILDER.bool("grave.enabled", true, Scope.SERVER);
	public static final ConfigOption<Integer> GRAVE_MINUTES = BUILDER.intRange("grave.despawn_minutes", 30, 0, 600, Scope.SERVER);
	public static final ConfigOption<HudCorner> HUD = BUILDER.choice("hud.corner", HudCorner.TOP_LEFT, Scope.CLIENT);

	public static final LyphConfig CONFIG = BUILDER.build();
}
```

puis, dans l'initialisation commune du mod (appelée par les deux loaders) :

```java
LyphConfigs.register(EssentialsConfig.CONFIG);
```

L'appel peut avoir lieu avant que LyphCore lui-même ait démarré (c'est le cas sur Fabric, qui ne garantit pas l'ordre des points d'entrée) : la configuration est prise en compte dès qu'il démarre.

## Lire et réagir
- `GRAVE.get()` : la valeur en vigueur. Pour une option serveur côté client : celle du serveur s'il fait tourner LyphCore, sinon la valeur par défaut. Pour une option de démarrage : celle lue au lancement.
- `GRAVE.onChange(enabled -> ...)` : appelé à chaque changement de la valeur en vigueur, sur le fil qui l'a changée (fil du serveur pour une option serveur, fil de rendu pour une option client). Jamais appelé pour une option de démarrage avant le redémarrage.
- Les mods ne changent pas les valeurs eux-mêmes : seuls les fichiers, la synchronisation et le menu le font.

## Types et sortes
| Méthode | Type | Écrit dans le fichier |
|---|---|---|
| `bool(key, défaut, sorte)` | `Boolean` | `true` / `false` |
| `intRange(key, défaut, min, max, sorte)` | `Integer` | `30` |
| `doubleRange(key, défaut, min, max, sorte)` | `Double` | `0.5` |
| `choice(key, défaut, sorte)` | une enum | `"top_left"` (nom en minuscules) |

Sortes (`Scope`) : `CLIENT`, `SERVER`, `STARTUP` (SPEC.md §4).

Clés : minuscules, chiffres et `_`, groupées par points (`grave.enabled`), uniques dans le mod. Une clé ne se renomme pas après une sortie : l'ancienne valeur des joueurs serait perdue (retombée au défaut).

## Textes (fichier de langue du mod)
| Clé | Contenu |
|---|---|
| `<mod_id>.config.<clé>` | Nom de l'option |
| `<mod_id>.config.<clé>.tooltip` | Infobulle (facultative) |
| `<mod_id>.config.<clé>.<constante en minuscules>` | Nom de chaque choix d'une option `choice` |

## Récupérer LyphCore dans un mod
Versions publiées : dépôt Maven public [Lyphmods/maven](https://github.com/Lyphmods/maven) (handbook, ENGINEERING.md), coordonnées `io.github.lyphmods.core:lyph_core-<module>:<version>+<minecraft>` (première : `0.1.0+26.3`, 2026-12-11). Montage validé par LyphEssentials (2026-12-11) : LyphCore embarqué et chargé sur les deux loaders.

`gradle.properties` du mod :
```properties
lyph_core_version=0.1.0+26.3
```

Dépôt, dans `settings.gradle` (`dependencyResolutionManagement`) ou dans le plugin `lyph-common` de `build-logic` :
```groovy
repositories {
	maven {
		name = 'Lyph'
		url = 'https://raw.githubusercontent.com/Lyphmods/maven/main'
		content { includeGroupAndSubgroups('io.github.lyphmods') }
	}
}
```

Dépendances :
```groovy
// common/build.gradle : compiler contre l'API
compileOnly "io.github.lyphmods.core:lyph_core-common:${lyph_core_version}"

// fabric/build.gradle : embarquer (jar-in-jar)
include(implementation("io.github.lyphmods.core:lyph_core-fabric:${lyph_core_version}"))

// neoforge/build.gradle : embarquer (jar-in-jar ; ModDevGradle accepte alors toute version égale ou plus récente)
jarJar(implementation("io.github.lyphmods.core:lyph_core-neoforge:${lyph_core_version}"))
```

Déclarer la dépendance au loader (version minimale de l'API utilisée). Avec le montage Lyph, mettre `lyph_core_version_min=0.1.0` dans `gradle.properties` et l'ajouter à la liste `expandProps` de `processResources` (plugin `lyph-common`), puis écrire `${lyph_core_version_min}` dans les deux fichiers :
- `fabric.mod.json` : `"depends": { "lyph_core": ">=${lyph_core_version_min}" }`
- `neoforge.mods.toml` :
```toml
[[dependencies.${mod_id}]]
modId = "lyph_core"
type = "required"
versionRange = "[${lyph_core_version_min},)"
ordering = "NONE"
side = "BOTH"
```

## Sortir une nouvelle version de LyphCore
Monter `version` dans `gradle.properties` (SemVer : correctif, ou version mineure pour un ajout à l'API) et pousser sur `main` après une CI verte sur `ci-check` : `publish.yml` publie dans Lyphmods/maven et pose le tag `v<version>` (DECISIONS.md, 2026-12-10). Puis monter `lyph_core_version` dans les mods qui ont besoin de la nouveauté.
