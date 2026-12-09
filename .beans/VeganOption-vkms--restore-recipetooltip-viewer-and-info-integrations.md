---
# VeganOption-vkms
title: Restore recipe/tooltip viewer and info integrations (REI, JEI, Jade, wthit)
status: todo
type: feature
priority: low
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-09T21:48:51Z
parent: VeganOption-ywbp
---

The old `integration/` directory (REI, JEI, Jade, wthit plugins) was removed during the Fabric port (bean aj8k). Reintroduce these integrations against their current Fabric APIs:

- REI description/category registration (`DescriptionRegistry.registerAllDescriptions` is currently uncalled)
- JEI recipe + relationship (in-game wiki) info
- Jade/wthit block/entity tooltips
- Also re-register crafting-info wiki entries that the removed REI description maker used to provide

## Notes from VeganOption-ol6m (recipe conversion)

`RecipeModifier.convertRecipes` already builds the two holder lists that the removed viewer plugins consumed, so the data is there to restore against:

- `Modifiers.recipes.newRecipeHolders` — the converted recipes. Pre-port JEI did `registration.addRecipes(RecipeTypes.CRAFTING, Modifiers.recipes.newRecipeHolders)` (`integration/jei/VeganOptionPlugin.java:82`) and REI wrapped each one in `DefaultCraftingDisplay.of(recipeHolder)` (`integration/rei/VeganOptionClientPlugin.java:39`).
- `Modifiers.recipes.oldRecipeHolders` — the vanilla recipes that were converted. Pre-port JEI hid them with `jeiRuntime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, Modifiers.recipes.oldRecipeHolders)` (`VeganOptionPlugin.java:68`), and REI used a visibility predicate that checked `Modifiers.recipes.oldRecipeHolders.contains(...)` (`VeganOptionClientPlugin.java:48`).

Both lists are currently dead: nothing outside `RecipeModifier.convertRecipes` reads them, so the restored viewer plugins are their only remaining consumers. The gameplay path itself is intact — `ConversionRecipe.matches` iterates `Modifiers.recipes.recipes`, so crafting with a substitute ingredient still resolves to the converted recipe.

Caveat to fix as part of this work: `oldRecipeHolders` is never cleared. `convertRecipes` runs from `SYNC_DATA_PACK_CONTENTS` on every player join and on reload, while `Modifiers` is a static singleton, so the list accumulates duplicates — and holders belonging to already-closed worlds — across data pack syncs in a long client session. Clear or rebuild it at the start of each conversion before handing it to a viewer.

## Piston crafting category (from VeganOption-ir0d)

Piston crafting is a third category alongside the crafting-conversion and wiki description ones, and it has the same shape of dead data. `PistonCraftingRegistry.getRecipes()` holds 7 recipes today: Egg (potato -> potato_starch), Seitan (wheat -> wheat_flour), VegetableOil, Soap, FrozenBubble, PlantMilk, Ink.

Pre-port each viewer had a full category for them:

- JEI `integration/jei/VeganOptionPlugin.java`: `RecipeType.create(ModInfo.MODID_LOWER, "piston_crafting", PistonCraftingRecipe.class)`, `addRecipeCategories(new PistonCraftingCategory(guiHelper))`, `addRecipes(PISTON_CRAFTING, PistonCraftingRegistry.getRecipes())`, plus a catalyst `new ItemStack(Items.PISTON)`.
- REI `integration/rei/VeganOptionClientPlugin.java`: `CategoryIdentifier` `veganoption:piston_crafting`, `registry.add(PistonCraftingDisplay.of(recipe))` per recipe, and `registerCategories` adding `new PistonCraftingCategory()`.

`PistonCraftingDisplay.of` is worth porting faithfully: it suppresses empty slots so item-only recipes do not render a blank fluid slot and fluid-only recipes do not render a blank item slot.

The lang keys already exist and are currently orphaned (`en_us.json:261-264`): `veganoption.jei.piston_crafting`, `.tooltip.fluid_input`, `.tooltip.fluid_output`, `.tooltip.fluid_amount`. The REI category consumed the fluid tooltips directly, so these can be reused rather than rewritten.

Two currently-dead methods this restore would revive, or that should be deleted if the new categories do not need them:

- `InputItemStack.resolve()` (`content/recipes/InputItemStack.java:46`) has zero callers. `PistonCraftingDisplay.of` was its only consumer; it expands an ingredient (including tag ingredients) into displayable `ItemStack`s.
- `PistonCraftingRegistry.getSubsetByInput` / `getSubsetByOutput` (`content/registry/PistonCraftingRegistry.java:22` and `:44`) have zero callers. Their last consumer was the removed NEI integration (`integration/nei/PistonCraftingHandler.java`), not JEI/REI, so they are optional for this work.

Design note: the JEI category drew the vanilla crafting-table texture as its background (`textures/gui/container/crafting_table.png`), which is why README:111 describes these recipes as "Piston + Potato crafted together". There is no crafting-table recipe — that was removed separately in `1aa558d`. Making the new category visually distinct from a crafting table would stop that confusion recurring.
