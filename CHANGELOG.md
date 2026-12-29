# Changelog

## 1.1.0
### Changed (needs ArchaicLib 2.17.64)
- Wendigo hunts for real: attacking now outranks wandering (the original let wandering interrupt the chase all the time).
- Climbs walls (only where they lead somewhere), ladders and vines; swims fast; pulls itself onto ledges and pillar tops; unstuck watchdog (repath, hop, opening search).

## 1.0.2
### Fixed
- No more freeze the first time a jumpscare/blood overlay or a horror mob shows up: pictures, models and post shaders are preloaded (needs ArchaicLib 2.16.64).

## 1.0.1
- Fixed: the four corpse blocks (bloody cow/pig/fox, sheep corpse) had no model (purple-black cube) - 1.20 blockstate paths were resolved as `block/block/...` in 1.12.

## 1.0.0
- First 1.12.2 port of Antlers 1.0.0 (1.19.2, by HP): Wendigo (hunting night form, fleeing day form, flute whistler), tomahawk, jerky, the four corpse blocks with flies, the taiga cabin, the Scarred blood overlay, gamerule `wendigoSpawns`.
- Rewritten on ArchaicLib 2.5.64 (geo engine, ModernGoals, ModernSpawns, ModernFeatures, ModernStructures, ModernOverlays, ModernParticles).
- Fixes vs the original: the tomahawk recipe had rows of different width (could not load); the day counter counted once per dimension.
- Test command `/antlers cabin [x z] | days <n> | state`.
