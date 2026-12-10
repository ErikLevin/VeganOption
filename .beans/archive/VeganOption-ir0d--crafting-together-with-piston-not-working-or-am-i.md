---
# VeganOption-ir0d
title: Crafting 'together with piston' not working or am I misunderstanding?
status: completed
type: task
priority: normal
created_at: 2026-12-08T02:07:48Z
updated_at: 2026-12-09T21:54:23Z
---

The readme says 'Piston + Potato crafted together creates Potato Starch'. I could not get it to work. Putting a Piston block and a Potato on the crafting table had no result. Is that what is meant, is it broken, or am I misunderstanding? Having a piston smash a potato in the world worked fine.

## Findings

The missing crafting-table recipe is not a migration bug. Two separate things were conflated by the README.

**"Crafted together" used to be literal.** A vanilla shapeless crafting-table recipe existed:

```json
// generated/resources/data/veganoption/recipes/potato_starch.json (pre-1aa558d)
{
  "type": "minecraft:crafting_shapeless",
  "ingredients": [
    { "item": "minecraft:potato" },
    { "item": "minecraft:piston" }
  ],
  "result": { "item": "veganoption:potato_starch" }
}
```

It was deleted in the 1.20-era datagen cleanup commit `1aa558d` ("Forgotten datagen"), along with its `advancements/recipes/food/potato_starch.json`. `1aa558d` is an ancestor of `e7e0210` ("port to Fabric for Minecraft 26.2"), so the removal predates the migration.

**The in-world path is intact.** `PistonCraftingRecipe` is registered in `Egg.finish()` (potato -> potato_starch); `PistonCraftingHandler.init()` runs from `VeganOption.onInitialize()`; `PistonBaseBlockMixin` and `PistonMovingBlockEntityMixin` are registered in `mixins.veganoption.json`. No `PISTON` item appears anywhere in current Java code.

**Real gap, and this one IS migration-caused:** the recipe-viewer integration is gone. No JEI/REI plugin remains in `src`, so the 7 registered piston recipes (Egg, Seitan, VegetableOil, Soap, FrozenBubble, PlantMilk, Ink) are invisible in game. `e7e0210` (the Fabric port) deleted `integration/jei/PistonCraftingCategory.java` and `integration/rei/piston/*`. The `veganoption.jei.piston_crafting*` lang keys (en_us.json:261-264) are orphaned, and `PistonCraftingRegistry.getSubsetByInput/getSubsetByOutput` are now dead code (last consumed by the long-gone NEI integration, so a restore may not need them). Restore is tracked in VeganOption-vkms.

**Stale docs:** README:111 and README:227 both claim a crafting-table path; neither potato starch nor wheat flour has one currently.

## Summary of Changes

Removed stale information from README about being able to craft potato starch or wheat flour on a crafting table together with a piston.
