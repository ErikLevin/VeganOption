---
# VeganOption-vkms
title: Restore recipe/tooltip viewer and info integrations (REI, JEI, Jade, wthit)
status: todo
type: feature
priority: low
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-09T21:04:06Z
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
