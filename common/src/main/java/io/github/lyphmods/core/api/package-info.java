/**
 * Public API of LyphCore, used by every other Lyph mod to declare its configuration.
 *
 * <p>LyphCore is embedded in each Lyph mod and the loader keeps only the newest copy, so this
 * package only ever grows: removing or changing a public signature is a breaking change
 * (docs/API.md, docs/DECISIONS.md). Nothing here imports Minecraft or a loader.
 */
package io.github.lyphmods.core.api;
