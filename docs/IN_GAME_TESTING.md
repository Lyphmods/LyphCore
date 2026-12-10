# Tests en jeu

Ce que Lyphmeno doit vérifier lui-même, une section par fonctionnalité, **sur les deux loaders** (`./gradlew :fabric:runClient`, `./gradlew :neoforge:runClient`) : ce qu'on doit voir, ce qui est attendu pour l'instant (limites connues).

## Mise en place (2026-12-10)
- Le jeu démarre sans erreur et LyphCore apparaît dans la liste des mods (NeoForge : « Mods » sur l'écran titre ; Fabric : seulement si Mod Menu est installé, sinon chercher `LyphCore loaded` dans le journal).

## Gestionnaire et options (étapes 2 à 4, 2026-12-10)
Seul mod Lyph installé pour l'instant : LyphCore lui-même, avec une option (« Bouton Lyph »). Ça suffit pour tout vérifier sauf les options serveur, qui arriveront avec le premier mod qui en déclare (voir plus bas).

1. **Bouton** : ouvrir un monde solo, Échap. Un petit bouton carré avec un « L » violet apparaît, à droite de la rangée de petites icônes du menu (sur NeoForge, à droite de l'icône « Mods »), sinon à gauche d'« Options », sinon en haut à gauche. Il ne doit chevaucher aucun bouton. Survol : infobulle « Mods Lyph ».
2. **Gestionnaire** : clic sur le bouton → écran « Mods Lyph » avec un bouton « LyphCore ». Clic → ses options : titre « Pour vous », option « Bouton Lyph : Automatique ». « Terminé » ramène en arrière.
3. **Option client** : passer « Bouton Lyph » à « En haut à gauche », revenir au menu Échap → le bouton est en haut à gauche. « Caché » → plus de bouton (le remettre depuis NeoForge : Mods → LyphCore → Config ; sur Fabric, dans `config/lyph/lyph_core-client.toml`, `pause_button = "auto"`). Fermer et relancer le jeu : le choix est conservé.
4. **Fichier** : `runs/client/config/lyph/lyph_core-client.toml` existe, lisible, avec un commentaire au-dessus de l'option. Y mettre une valeur absurde (`pause_button = "nimporte"`), relancer → avertissement dans le journal, l'option revient à « Automatique » et le fichier est réparé.
5. **NeoForge seulement** : écran titre → Mods → LyphCore → bouton « Config » → ouvre le gestionnaire.
6. **Avec Mod Menu (Fabric)** si installé : vérifier que le bouton Lyph ne chevauche pas son bouton « Mods » (COMPATIBILITY.md).

Attendu pour l'instant : l'icône est provisoire ; pas d'entrée depuis Mod Menu sur Fabric (TODO).

## Options serveur (à vérifier avec le premier mod qui en déclare, ex. LyphEssentials)
- En solo : modifiables ; le fichier `saves/<monde>/lyph/<mod>-server.toml` change aussitôt ; un autre monde garde ses propres valeurs.
- Sur un serveur (`./gradlew :<loader>:runServer`, puis se connecter) : grisées pour un joueur normal, avec l'infobulle « Seuls les opérateurs… » ; après `/op <joueur>` et réouverture du menu, modifiables ; un changement est vu tout de suite par un deuxième joueur.
- Sur un serveur sans LyphCore : « Indisponible : ce serveur ne fait pas tourner LyphCore ».
