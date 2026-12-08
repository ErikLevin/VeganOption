---
# VeganOption-2sss
title: Port False Morel production to vanilla Composter, remove redundant mod Composter
status: draft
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

But the en_us.json describes more features and details:

```json
{
  "_comment": "Composting",
  "item.veganoption.rotten_plants": "Rotten Plants",
  "item.veganoption.rotten_plants.vowiki.crafting": "To create %1$s, fill the [[veganoption:composter]] with only \"green\" materials. See the \"{veganoption.jei.composting}\" tab for the list of materials.",
  "block.veganoption.composter": "Composter",
  "item.veganoption.composter": "Composter",
  "block.veganoption.composter.vowiki.usage": "A %1$s can be used to turn plant matter into [[veganoption:compost]] or [[veganoption:rotten_plants]].\\n\\nTo create [[veganoption:compost]], fill the %1$s with a mixture of \"green\" and \"brown\" materials. To create [[veganoption:rotten_plants]], only use \"green\" materials. See the \"{veganoption.jei.composting}\" tab for the list of \"green\" and \"brown\" materials.\\n\\nThe higher the temperature inside the composter, the faster the material will decompose. The speed that the temperature increases is determined by 3 factors:\\n\\n1) The last time the compost was tumbled (sneak + use the %1$s with an empty hand to tumble it)\\n\\n2) The fullness of the composter (the more full it is, the faster it will decompose)\\n\\n3) The ratio of \"green\" to \"brown\" materials (a ratio of 2:1 provides the maximum speed)\\n\\nIf the %1$s has not been tumbled in a while, it will start to lose its heat. Every time the %1$s is tumbled, it will lose heat initially, but will gain more heat in the long run. The %1$s should be tumbled about twice every Minecraft day.\\n\\n[[minecraft:comparator]] output from the %1$s is based on its current temperature.",
  "block.veganoption.compost": "Compost",
  "item.veganoption.compost": "Compost",
  "block.veganoption.compost.vowiki.crafting": "To create %1$s, fill the [[veganoption:composter]] with a mixture of \"green\" and \"brown\" materials. See the \"{veganoption.jei.composting}\" tab for the list of materials.",
  "block.veganoption.compost.vowiki.usage": "%1$s provides passive improvement to adjacent [[minecraft:farmland]]. Under ideal conditions — under shade, in a biome of moderate temperature, with access to moisture either through adjacent water or humidity – fungi may grow on it. In such conditions, mushroom spores, including the [[veganoption:false_morel]], can be planted in %1$s.",
  "block.veganoption.mushroom_compost": "Mushroom Compost",
  "item.veganoption.mushroom_compost": "Mushroom Compost",
  "block.veganoption.mushroom_compost.vowiki.usage": "%1$s is [[veganoption:compost]] which has had mushroom spores planted inside of it. Like regular compost, it will provide passive improvement to adjacent [[minecraft:farmland]]. Growing mushrooms in compost requires shade, a moderate temperature, and moisture via high humidity or adjacent water. Mushrooms will take a long time to initially sprout, after which they will grow significantly faster than they spread under normal circumstances. Eventually the nutrients in the compost will be spent, at which point it can be recomposted.",
  "block.veganoption.spent_compost": "Spent Compost",
  "item.veganoption.spent_compost": "Spent Compost",
  "item.veganoption.fertilizer": "Fertilizer",
  "item.veganoption.fertilizer.vowiki.usage": "%1$s is a [[minecraft:bone_meal]] alternative.",
  "veganoption.gui.composter.name": "Composter",
  "veganoption.gui.composter.tumble": "Tumble Composter",
  "veganoption.gui.composter.tumble.desc": "Every time the composter is tumbled, it will lose heat initially, but will gain more heat in the long run. The composter should be tumbled about twice every Minecraft day.",
  "veganoption.gui.composter.temperature": "Temperature: %s",
  "veganoption.gui.composter.temperature.desc": "Temperature increase is determined by:\\n- The last time the composter was tumbled\\n- The fullness of the composter\\n- The ratio of \"green\" to \"brown\" materials (a ratio of 2:1 is ideal)",
  "veganoption.gui.composter.composting": "Composting: %s",
  "veganoption.gui.composter.composting.desc": "The higher the temperature inside the composter, the faster the material will decompose."
}
```

Vanilla now has its own Composter. So we need to remove the Composter block from the mod. The question is, should we keep any of the mod's Composter's functionality, porting it over to the vanilla Composter?

To summarize what the actual features of this mod's composting system is.

1. It can produce Rotten Plants (Rotten Flesh alternative)
   - I guess for completeness, covering every non-vegan resource with an alternative, we need to keep some way to produce a Rotten Flesh alternative.
2. It can produce Compost blocks. These provide a "passive improvement" to surrounding farmland.
   - Not important. Vanilla Composter produces Bone Meal, which itself is a farming boost.
3. Mushrooms can grow on/in? Compost blocks.
   - Neat but not very important. Mushrooms are already vegan and can be found elsewhere.
4. False Morel (Spider Eye alternative) can appear on Compost blocks.
   - There is already another Spider's Eye alternative, a Doll's Eye. So it is not important to keep the False Morel.
5. Compost can be crafted (with Saltpeter) into Fertilizer (Bone Meal alternative).
   - Vanilla Composter already produces Bone Meal. We could change that to Fertilizer to have composting produce a resource with a "vegan name". (It _is_ a little concerning that bone meal spews out of a composter!)
6. The mod's composting is a whole process with tumbling, temperature. Vanilla composting is much simpler, just put organic material in and after a certain amount, a Bone Meal pops out.

So, which of the above features to port over to vanilla's Composter?
