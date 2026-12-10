# Spécification de LyphCore

Ce que fait la bibliothèque, vu du joueur puis vu d'un autre mod Lyph, et ce qui se passe dans les cas limites. Les choix marqués **(proposé)** attendent la validation de Lyphmeno (questions en bas de page) ; le reste est décidé (handbook, BRAND.md, décision du 2026-12-10, et DECISIONS.md).

_Dernière mise à jour : 2026-12-10 (réponses de Lyphmeno : bouton, opérateurs, licence)._

## 1. Rôle
LyphCore est la bibliothèque commune à tous les mods Lyph. Elle fait trois choses, et rien d'autre tant que deux mods n'ont pas besoin d'autre chose :
1. la **configuration** de chaque mod Lyph (déclaration des options, fichiers, valeurs) ;
2. le **gestionnaire de mods** : un bouton « Lyph » dans le menu Échap, qui liste les mods Lyph installés et leurs options ;
3. la **synchronisation** serveur → client des réglages qui valent pour tout le monde.

Elle n'ajoute ni bloc, ni objet, ni recette. Installée seule, elle ne fait rien de visible à part le bouton (§3, cas « aucun mod Lyph »).

## 2. Distribution : embarquée dans chaque mod
- Chaque mod Lyph **embarque** LyphCore dans son jar (jar-in-jar : `include` sur Fabric, `jarJar` sur NeoForge). Le joueur n'installe rien en plus.
- Plusieurs mods Lyph installés, chacun avec sa copie : le loader n'en charge **qu'une**, la plus récente.
- Conséquence : l'**API ne fait qu'ajouter** d'une version à l'autre. Retirer ou changer une méthode publique est un changement cassant (`!`, `BREAKING CHANGE`, version majeure, entrée dans DECISIONS.md), à éviter.
- Chaque mod Lyph déclare la version minimale de LyphCore dont il a besoin. Si la copie la plus récente est quand même trop vieille (cas impossible avec le jar-in-jar, sauf jar installé à la main), le loader refuse de lancer le jeu avec un message clair.
- LyphCore peut aussi être installé seul (page Modrinth à part, plus tard), sans changer ce qui précède.

## 3. Le gestionnaire (menu Échap)
- Un bouton **« Lyph »** dans le menu Échap (en jeu, solo comme multijoueur). Forme et place (validé par Lyphmeno, 2026-12-10) : un petit bouton carré avec l'icône Lyph, à gauche du bouton « Options », comme le bouton de langue de l'écran titre, pour ne pas décaler les boutons vanilla ni ceux d'autres mods.
- Pour éviter les conflits avec d'autres mods qui ajoutent des boutons à ce menu : la position est calculée **à partir du bouton « Options » trouvé à l'ouverture de l'écran** (pas de coordonnées fixes) ; si la place est déjà prise par un autre bouton, LyphCore prend la place de secours à droite de « Options », puis le coin en haut à gauche ; une option client permet de déplacer ou de cacher le bouton. Mods à tester (COMPATIBILITY.md) : Mod Menu, et ceux du pack qui touchent au menu Échap.
- L'écran liste les **mods Lyph installés** (ceux qui ont déclaré leur configuration), avec leur nom et leur version. Un clic sur un mod ouvre ses options.
- Le même écran s'ouvre aussi depuis la liste des mods du loader : bouton « Config » de NeoForge, et Mod Menu sur Fabric s'il est installé **(proposé)**.
- Cas « aucun mod Lyph » (LyphCore installé seul) : l'écran dit qu'aucun mod Lyph n'est installé.

## 4. Les trois sortes d'options
| Sorte | Exemples | Qui décide | Effet | Où c'est rangé |
|---|---|---|---|---|
| **Client** | affichage, sons, infobulles | chaque joueur, pour lui | immédiat | `config/lyph/<mod_id>-client.toml` sur sa machine |
| **Serveur** (gameplay) | la tombe à la mort | le propriétaire du monde, pour tous | immédiat, envoyé aux joueurs connectés | **(proposé)** dans la sauvegarde du monde : `<monde>/serverconfig/<mod_id>-server.toml` ; un nouveau monde part des valeurs par défaut |
| **Démarrage** (contenu enregistré) | couper une recette, un comportement d'objet | le propriétaire de l'instance | au prochain lancement du jeu ou du serveur (signalé « redémarrage nécessaire ») | `config/lyph/<mod_id>-startup.toml` |

Un bloc ou un objet ne se retire jamais par une option : Minecraft fige la liste au lancement et les mondes qui le contiennent l'abîmeraient. Le désinstaller, c'est retirer le jar.

### Qui peut changer une option serveur
- En **solo** (et en LAN), le joueur qui héberge le monde.
- Sur un **serveur**, un **opérateur** (validé par Lyphmeno, 2026-12-10). Techniquement : niveau de permission 2 ou plus, comme les commandes d'op telles que `/gamerule`, ce qui suit le réglage `op-permission-level` du serveur. Les autres voient la valeur, grisée, avec une infobulle « réservé aux opérateurs ».
- Le serveur vérifie la permission à **chaque** demande de changement : un client modifié ne peut rien changer sans elle.
- Les options de démarrage se changent dans le menu seulement en solo ; sur un serveur, dans le fichier du serveur.

### Cas limites
- **Serveur sans LyphCore** (vanilla, ou sans le mod) : les options serveur et de démarrage du mod sont affichées « indisponibles sur ce serveur » ; les options client restent utilisables.
- **Versions différentes** entre client et serveur : le serveur envoie ce qu'il connaît ; une option que le client ne connaît pas est ignorée, une option que le serveur n'envoie pas garde sa valeur par défaut, affichée grisée.
- **Fichier modifié à la main avec une valeur invalide** (texte au lieu d'un nombre, hors bornes, clé inconnue) : la valeur par défaut est utilisée pour cette option seulement, avec un avertissement dans le journal ; le fichier est réécrit proprement à la prochaine sauvegarde, sans effacer les autres options.
- **Fichier absent** : créé avec les valeurs par défaut et un commentaire par option.
- **Deux opérateurs changent la même option** au même moment : le dernier arrivé au serveur gagne, et tous les clients reçoivent la valeur finale.

## 5. Types d'options (proposé)
Booléen, entier borné (curseur), nombre décimal borné, énumération (liste de choix). D'autres types seulement quand un mod en a besoin.

Chaque option a : une clé (`snake_case`, unique dans le mod, groupable par préfixe : `grave.enabled`), une valeur par défaut, sa sorte (§4), et ses textes traduits dans le fichier de langue du mod (`<mod_id>.config.<clé>` et `<mod_id>.config.<clé>.tooltip`).

## 6. Format des fichiers (proposé)
TOML simple, lisible et modifiable à la main, une option par ligne, son commentaire au-dessus (description, valeur par défaut, bornes). Lu et écrit par LyphCore lui-même (package `core`, Java pur) : pas de bibliothèque de configuration tierce (handbook, ENGINEERING.md).

## 7. Pour un autre mod Lyph : l'API
Esquisse **(proposé)**, à figer à l'étape 1 dans API.md :

```java
public static final LyphConfig CONFIG = LyphConfig.builder("lyph_essentials")
		.server("grave.enabled", true)
		.client("zoom.key_hold", false)
		.startup("grave.recipe_enabled", true)
		.intRange("grave.despawn_minutes", 30, 0, 600, Scope.SERVER)
		.build();

// à l'usage
if (CONFIG.bool("grave.enabled")) { ... }
```

- Le mod déclare sa configuration au démarrage (`LyphCore.register(CONFIG)`) ; c'est ce qui le fait apparaître dans le gestionnaire.
- Il peut écouter un changement (`CONFIG.onChange("grave.enabled", value -> ...)`) pour réagir sans redémarrage.
- Seul le package `api` est utilisé par les autres mods ; le reste de LyphCore peut changer librement.

## Hors périmètre (pour l'instant)
- Désactiver un mod Lyph entier d'un clic (on coupe ses options, pas son contenu).
- Gérer les mods non Lyph.
- Profils de configuration, import et export.

## Questions ouvertes (Lyphmeno)
1. Options serveur rangées **par monde** (chaque monde a ses réglages) plutôt qu'une fois pour toute l'installation (§4) ?
2. Comment les autres mods récupèrent LyphCore pour leur build (et leur CI) : un petit dépôt **public** `Lyphmods/maven` qui ne contient que les jars publiés (simple, lisible sans jeton ; les dépôts des mods restent privés), Modrinth Maven (demande la page Modrinth), ou GitHub Packages (demande un jeton même pour lire) ? Proposé : `Lyphmods/maven`.
