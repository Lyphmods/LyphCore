# Compatibilité avec les autres mods

Règles : Lyphmods/handbook, ENGINEERING.md (API du loader avant les mixins, jamais `@Overwrite`, MixinExtras plutôt que `@Redirect`, `compat/` isolé).

## Nos mixins
Aucun : le bouton passe par les événements d'écran des loaders (`ScreenEvents.AFTER_INIT`, `ScreenEvent.Init.Post`), le réseau par leurs API.

| Mixin | Loader | Cible | Type | Pourquoi aucune API ne convient | Risque de conflit |
|---|---|---|---|---|---|

## Points de friction connus
- **Menu Échap** : d'autres mods y ajoutent des boutons. Le bouton Lyph se place d'après les boutons réellement présents et ne prend jamais une place occupée (SPEC.md §3) ; s'il n'en trouve aucune, il ne s'affiche pas et le journal le dit. L'option « Bouton Lyph » permet de le déplacer ou de le cacher.
- **Canaux réseau** : optionnels sur NeoForge ; un client ou un serveur sans LyphCore se connecte normalement.

## Mods cibles
| Mod | Version testée | État | Notes |
|---|---|---|---|
| Sodium | | Non testé | |
| Iris + Bliss | | Non testé | |
| ImmediatelyFast | | Non testé | |
| Entity Culling | | Non testé | |
| Lithium | | Non testé | |
| Mod Menu | | Non testé | Ajoute un bouton « Mods » au menu Échap : vérifier que le bouton « Lyph » ne le chevauche pas (SPEC.md §3) |
