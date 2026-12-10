# Architecture

Organisation multiloader (handbook, ENGINEERING.md). Package racine : `io.github.lyphmods.core`.

```
build-logic/   plugins Gradle partagés : lyph-common (dont la publication Maven), lyph-loader
common/        Minecraft vanilla (NeoForm), aucun import de loader
  api/         API publique pour les autres mods Lyph (Java pur ; ne fait qu'ajouter)
  core/        Java pur (aucun import Minecraft ni loader), testé par JUnit
  config/      fichiers de configuration : où ils sont, quand on les lit et les écrit
  sync/        réseau : paquets et logique serveur / client
  client/      écrans et bouton du menu Échap (client uniquement)
  platform/    ce que le code commun demande au loader
fabric/        points d'entrée Fabric (commun et client), implémentation de Platform
neoforge/      points d'entrée NeoForge (commun et client), implémentation de Platform
```

## `api`
| Classe | Rôle |
|---|---|
| `LyphConfig` | La configuration d'un mod ; son `Builder` déclare les options |
| `ConfigOption` | Une option : `get()`, `onChange()` |
| `Scope` | Les trois sortes : `CLIENT`, `SERVER`, `STARTUP` |
| `LyphConfigs` | `register()` : enregistre une configuration auprès de LyphCore |

## `core` (Java pur)
| Classe | Rôle |
|---|---|
| `Option` | Implémentation de `ConfigOption` : valeur en vigueur, valeur enregistrée (démarrage), écouteurs |
| `OptionType` | Types (booléen, entier, décimal, choix) : lecture, écriture, bornes ; même texte pour fichier et réseau |
| `ConfigRegistry` | Les configurations enregistrées ; prévient les écouteurs, même arrivés après |
| `TomlFile` | Lecture tolérante et écriture du petit TOML de LyphCore |
| `ConfigLoader` | Applique les valeurs lues : défaut pour une valeur absente ou invalide, clé inconnue retirée |
| `ConfigStore` | Lit et écrit un fichier (écriture atomique), nom des fichiers |
| `EditAccess` | Qui peut changer quoi, d'où (menu et serveur appliquent la même règle) |

## Le reste de `common`
| Classe | Rôle |
|---|---|
| `LyphCore` | Point d'entrée commun : `init(Platform)`, journal, identifiants |
| `LyphCoreConfig` | Les options de LyphCore lui-même (place du bouton) |
| `config.ConfigService` | Fichiers client et démarrage dans `config/lyph/` dès l'enregistrement d'un mod ; fichiers serveur dans `<monde>/lyph/` pendant qu'un monde tourne ; sauvegarde à chaque changement |
| `sync.ServerOptionsPayload` | Serveur → client : valeurs des options serveur, et si le joueur peut les changer |
| `sync.RequestServerOptionsPayload` | Client → serveur : demande de valeurs fraîches (ouverture du menu) |
| `sync.SetServerOptionPayload` | Client → serveur : demande de changement d'une option serveur |
| `sync.ServerSync` | Côté serveur : chargement du monde, envoi aux joueurs, changement réservé à l'hôte ou aux opérateurs |
| `sync.ClientSync` | Côté client : applique les valeurs reçues, oublie le serveur à la déconnexion ; aucune classe client, donc enregistrable depuis le code commun |
| `client.PauseButton` | Place le bouton Lyph dans le menu Échap sans chevaucher les boutons existants |
| `client.LyphModsScreen` | Le gestionnaire : un bouton par mod Lyph |
| `client.ModOptionsScreen` | Les options d'un mod, par sorte, grisées selon `EditAccess` |
| `client.OptionWidgets` | Bouton oui/non, bouton de choix, curseur ; infobulles |
| `client.PendingChanges` | Applique les changements (curseurs : quelques ticks après le dernier mouvement) |

## Chemin d'un changement d'option serveur
Menu (client) → `SetServerOptionPayload` → `ServerSync.onSet` vérifie hôte ou opérateur → `ConfigService.changeServer` (valeur + fichier du monde) → `ServerOptionsPayload` à tous les joueurs → `ClientSync.receive` → l'écran se reconstruit. En solo, le même chemin passe par le serveur intégré.
