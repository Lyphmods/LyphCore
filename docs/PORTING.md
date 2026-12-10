# Portage vers une nouvelle version de Minecraft

## Procédure
1. Mettre à jour `gradle.properties` : Minecraft, NeoForm, Fabric (https://fabricmc.net/develop) et NeoForge (https://projects.neoforged.net/neoforged/neoforge).
2. `./gradlew build` : corriger, `common` d'abord puis chaque loader, les erreurs de compilation en suivant l'inventaire ci-dessous.
3. Vérifier chaque mixin dans les nouvelles sources : la cible existe-t-elle encore, au même endroit ? (Aucun mixin pour l'instant.)
4. Repasser la liste de `IN_GAME_TESTING.md` sur les deux loaders et les mods cibles de `COMPATIBILITY.md`.
5. Noter dans `DECISIONS.md` ce qui a changé.

Le package `core` et `api` ne touchent pas au jeu : ils ne bougent pas.

## Inventaire des points de contact avec Minecraft
| Classe ou méthode | Module | Utilisée par | Pourquoi |
|---|---|---|---|
| `Identifier.fromNamespaceAndPath` | common | `LyphCore.id` | Identifiants des paquets et de l'icône |
| `CustomPacketPayload`, `CustomPacketPayload.codec`, `StreamCodec.unit`, `FriendlyByteBuf` (`readUtf`, `writeUtf`, `readVarInt`…) | common | `sync.*Payload` | Paquets |
| `MinecraftServer#getWorldPath(LevelResource.ROOT)` | common | `ServerSync` | Dossier du monde (`<monde>/lyph/`) |
| `MinecraftServer#isSingleplayerOwner(NameAndId)`, `#getProfilePermissions(NameAndId).hasPermission(Permissions.COMMANDS_GAMEMASTER)`, `#getPlayerList().getPlayers()` | common | `ServerSync` | Hôte ou opérateur ; diffusion |
| `ServerPlayer#nameAndId()`, `#level().getServer()`, `#getName()` | common | `ServerSync` | Idem |
| `Minecraft#level`, `#hasSingleplayerServer()`, `Minecraft.gui.setScreen`, `Minecraft.gui.screen()` | common | `client.*` | Contexte du joueur, navigation (en 26.3, l'écran courant est passé de `Minecraft` à `Minecraft.gui`) |
| `OptionsSubScreen` (`addOptions`, `list.addSmall`), `StringWidget`, `Button.builder`, `CycleButton.onOffBuilder` / `builder` / `ValueListSupplier`, `AbstractSliderButton` (`value`, `updateMessage`, `applyValue`), `Tooltip.create`, `SpriteIconButton.builder(...).sprite(...)` | common | `client.*` | Écrans, sans aucun rendu fait à la main (le rendu a changé en 26.3 : `GuiGraphicsExtractor`) |
| `PauseScreen`, `TranslatableContents` (`menu.options`) | common | `PauseButton` | Trouver le menu Échap et son bouton Options |
| `Language.getInstance().has` | common | `OptionWidgets` | Infobulle facultative |
| Sprite `lyph_core:icon/lyph` (`textures/gui/sprites/icon/lyph.png`) | common | `PauseButton` | Icône du bouton |
| Fabric : `PayloadTypeRegistry.clientboundPlay/serverboundPlay`, `ServerPlayNetworking`, `ClientPlayNetworking`, `ServerLifecycleEvents.SERVER_STARTING/SERVER_STOPPED`, `ServerPlayConnectionEvents.JOIN`, `ClientPlayConnectionEvents.DISCONNECT`, `ScreenEvents.AFTER_INIT`, `Screens.getWidgets` | fabric | points d'entrée | Réseau, cycle de vie, bouton |
| NeoForge : `RegisterPayloadHandlersEvent` (`optional()`), `PacketDistributor`, `ClientPacketDistributor`, `connection.hasChannel`, `ServerAboutToStartEvent`, `ServerStoppedEvent`, `PlayerEvent.PlayerLoggedInEvent`, `ClientPlayerNetworkEvent.LoggingOut`, `ScreenEvent.Init.Post`, `IConfigScreenFactory`, `FMLPaths`, `FMLEnvironment.getDist()`, `ModList` | neoforge | points d'entrée | Idem, et bouton « Config » de la liste des mods |
