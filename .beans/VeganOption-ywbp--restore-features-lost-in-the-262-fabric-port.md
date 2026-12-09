---
# VeganOption-ywbp
title: Restore features lost in the 26.2 / Fabric port
status: todo
type: epic
priority: normal
created_at: 2026-12-09T21:01:15Z
updated_at: 2026-12-09T21:01:15Z
---

Umbrella for the work needed to bring back functionality that was dropped, stubbed, or approximated when the project was ported to Fabric for Minecraft 26.2 (bean aj8k).

Children:

- kv9c — small gameplay features lost in the port: basin light emission, burlap boots on powder snow, brewing mixes, item/block tint sources, plastic egg contained-item rendering.
- vkms — the removed `integration/` plugins (REI, JEI, Jade, wthit), including the recipe-viewer wiring that `RecipeModifier.newRecipeHolders` / `oldRecipeHolders` were built for.
- z85c — the removed NeoForge data generation suite and the hand-converted resources that replaced it.
- uh9w — post-port regression where block item usage/crafting descriptions became unreachable because 26.2 changed the description id shape.

Already fixed, listed for context: ol6m — the first single-player world load failed because `MiscHelper` cached the server from a static initializer.

Scope: only work that restores pre-port behavior. New features, reworks, and version bumps belong elsewhere.
