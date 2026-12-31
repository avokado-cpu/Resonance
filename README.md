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

See the full Claude handoff / engineering specification for detailed behavior, edge cases, and test criteria. These are requirements, not claims that the features are already implemented.

## Build
GitHub Actions builds the mod on pushes and pull requests. The resulting JAR is uploaded as a workflow artifact.

## Server configuration
Gameplay settings are stored in Forge's server config so the logical server remains authoritative. Trader encounter detection range defaults to 12 blocks and the nearby sound broadcast radius defaults to 24 blocks; both are configurable by the server owner. These are initial defaults and will be validated during multiplayer testing.

## Automated tests
The build runs JUnit tests for cooldown timing, including first encounter, active cooldown, exact expiry, zero cooldown, and a backwards system clock.

## Current trader encounter implementation
The first encounter detector targets Minecraft's vanilla `WanderingTrader`. A scare may trigger when that trader becomes newly visible within 12 blocks, inside the player's forward view cone, and with line of sight unobstructed. The per-player cooldown is persistent. The sound is emitted at the trader's position with a 24-block nearby broadcast radius; the trader itself remains the only visual scare. These initial distance/view-cone values are implementation defaults and will be checked in live multiplayer testing.
