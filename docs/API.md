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

L'appel peut avoir lieu avant que LyphCore lui-même ait démarré : la configuration est prise en compte dès qu'il démarre.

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
Par le dépôt Maven public [Lyphmods/maven](https://github.com/Lyphmods/maven) (handbook, ENGINEERING.md) ; le détail du `build.gradle` (dépendance et jar-in-jar sur chaque loader) sera ajouté ici à l'étape 5, avec la première version publiée.
