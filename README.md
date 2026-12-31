# Resonance

A standalone Minecraft Forge mod for Minecraft 1.20.1.

## Development target
- Minecraft: 1.20.1
- Forge: 47.4.28
- Java: 17
- Mappings: Mojang official

The project is being built from a clean repository. The mod ID and package namespace are provisional until the final project identity is approved.

## Confirmed design requirements

- The public mod/repository ships without custom audio assets. Users add their own sounds, including `compramos` and `ben_gelemem`, through Sound Workshop.
- The trader itself is the jumpscare. There is **no separate jumpscare visual effect or overlay**. When the player encounters the trader, the trader's own appearance/presence is the scare.
- The jumpscare sound is broadcast to nearby players as well, not only to the player encountering the trader. It must not be broadcast server-wide.
- Leash alarm plays only when a leash held by the player genuinely snaps due to distance; not for manual detachment or unrelated detach causes.
- Sound Workshop displays original sound entries in white and modified entries in yellow.
- Toggle controls show ON on the right in green and OFF on the left in red.
- Sound Workshop supports item-specific break sounds.
- Provide the operator-only test command `/resonance cooldown reset [player]` to clear one player's or all players' saved trader cooldowns.

See the full engineering specification for detailed behavior, edge cases, and test criteria. These are requirements, not claims that the features are already implemented.

## Build
GitHub Actions builds the mod on pushes and pull requests. The resulting JAR is uploaded as a workflow artifact.

## Server configuration
Gameplay settings are stored in Forge's server config so the logical server remains authoritative. Trader encounter detection range defaults to 12 blocks and the nearby sound broadcast radius defaults to 24 blocks. Sound volume remains fixed at 1.0 independently of the configured broadcast radius.

## Automated tests
The build runs JUnit tests for cooldown timing, including first encounter, active cooldown, exact expiry, zero cooldown, and a backwards system clock. It also tests trader view-cone geometry, exact three-dimensional sound radius boundaries, and the pure leash-snap policy.

## Current trader encounter implementation
The first encounter detector targets Minecraft's vanilla `WanderingTrader`. A scare may trigger when that trader becomes newly visible within the configured range, inside the player's forward view cone, and with line of sight unobstructed. The per-player cooldown is persistent. The sound is sent as a positional sound packet only to players inside the configured broadcast radius; the trader itself remains the only visual scare. These initial view-cone values will be checked in live multiplayer testing.

## Current leash alarm hook
The leash alarm is attached to the two vanilla distance-break call sites in `PathfinderMob.tickLeash`, rather than inferred from a generic leashed/unleashed state change. It checks that the leash holder is a server player and that the same vanilla distance threshold has been exceeded. Runtime verification is still required for the Mixin call-site target and for manual-detach/death/unload negative cases.
