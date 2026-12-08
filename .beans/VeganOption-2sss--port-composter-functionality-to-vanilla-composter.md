---
# VeganOption-2sss
title: Port False Morel production to vanilla Composter, remove redundant mod Composter
status: todo
type: task
priority: normal
created_at: 2026-12-06T03:46:49Z
updated_at: 2026-12-08T00:02:55Z
---

This mod added a Composter block. Here is the information from the README about composting:

```markdown
#### Composting

- Chest + Sticks crafted together creates a Composter
- "Green" materials alone in a Composter creates ![](resources/assets/veganoption/textures/item/rotten_plants.png) Rotten Plants (Rotten Flesh alternative)
- "Green" + "brown" materials together in a Composter creates ![](resources/assets/veganoption/textures/block/compost.png) Compost
- Compost provides passive improvement to adjacent Farmland
- Compost + [Saltpeter](#saltpeter) crafted together creates ![](resources/assets/veganoption/textures/item/fertilizer.png) Fertilizer (Bone Meal fertilizer alternative)
- In ideal mushroom growing conditions, compost will sometimes sprout mushrooms, including the ![](resources/assets/veganoption/textures/block/false_morel.png) False Morel (Spider Eye alternative)
  - Mushrooms, including the [False Morel](#false-morel), can be placed in Compost as spores to grow them at a faster rate than their natural spread, at the cost of eventually depleting the compost of its nutrients. Spent compost can be recycled into more compost as a brown material.

> _References: [The Carbon:Nitrogen Ratio (C:N)](http://www.homecompostingmadeeasy.com/carbonnitrogenratio.html)_
```

Vanilla has since implemented its own Composter, which produces Bone Meal.
So we no longer need a duplicate Composter block from this mod.

Port the mod's Composter's False Morel generation functionality into the vanilla Composter.
Do not port any other behaviour of the mod's Composter into the vanilla Composter - keep the vanilla Composter's construction recipe, behaviour of how to get Bone Meal, and everything else.

Finally clean up unwanted entities:
Remove the mod's composter.
Remove the Rotten Plants item, I think it is no longer possible to produce. Stop and ask if this is a wrong assumption.
Remove the Fertilizer item, I think it is no longer possible to produce. Stop and ask if this is a wrong assumption.
