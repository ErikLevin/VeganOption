---
# VeganOption-irz8
title: Remove redundant Sulfur; use vanilla's
status: completed
type: task
priority: high
created_at: 2026-12-06T04:00:48Z
updated_at: 2026-12-07T00:40:43Z
---

This mod added a Sulfur item.

Vanilla has since added its own Sulfur block.

Remove the mod's Sulfur and use vanilla Sulfur block in its place in recipes.

## Todos

- [x] Remove the sulfur item registration (Gunpowder module)
- [x] Point the forge:dusts/sulfur tag at vanilla sulfur
- [x] Update gunpowder recipe advancement criterion
- [x] Remove the netherrack sulfur loot modifier (sourcing Sulfur is like in vanilla now)
- [x] Remove sulfur lang entries (en_us, zh_cn, ru_ru)
- [x] Remove sulfur item assets (items json, model json, texture)
- [x] Update README
- [x] Verify build

## Summary of Changes

Removed the mod's redundant Sulfur item; recipes now use vanilla's Sulfur block (added in Minecraft 26.2).

- Removed the sulfur item registration from the Gunpowder module (saltpeter is unchanged)
- The gunpowder recipe still targets the `#forge:dusts/sulfur` tag for cross-mod compatibility; the tag now contains `minecraft:sulfur` instead of `veganoption:sulfur`
- The gunpowder recipe advancement criterion now checks for the updated tag
- Removed the sulfur lang entries (en_us, zh_cn, ru_ru) and item assets (item definition, model, texture)
- Updated the README Sulfur section to reflect the vanilla item
- `./gradlew build` passes
