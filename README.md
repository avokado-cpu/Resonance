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
- Trader jumpscare visual effect is shown only to the player who encounters the trader. Its sound is broadcast to nearby players as well.
- Leash alarm plays only when a leash held by the player genuinely snaps due to distance; not for manual detachment or unrelated detach causes.
- Sound Workshop displays original sound entries in white and modified entries in yellow.
- Toggle controls show ON on the right in green and OFF on the left in red.
- Sound Workshop supports item-specific break sounds.
- Provide a test-only command to reset the trader jumpscare cooldown.

See the full Claude handoff / engineering specification for detailed behavior, edge cases, and test criteria. These are requirements, not claims that the features are already implemented.

## Build
GitHub Actions builds the mod on pushes and pull requests. The resulting JAR is uploaded as a workflow artifact.
