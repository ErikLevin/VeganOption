---
# VeganOption-pylx
title: Remove basin?
status: draft
type: task
created_at: 2026-12-08T22:44:40Z
updated_at: 2026-12-08T22:44:40Z
---

This mod adds a Basin block. From the en_us.json:

> %1$s is a simple fluid tank that holds up to 1 buckets worth of fluid. By default, it has a lid, but when a redstone signal is applied, the lid is removed and it acts as a fluid hopper (fluid blocks will flow into it).\\n\\nWhen container items (buckets, bottles, etc) are dropped inside an open %1$s, they will be filled with the fluid inside the %1$s if possible.

What is the purpose of this item, why is it in this mod? Is it actually required for any of the "vegan" resources?
If not I would consider removing it, to keep the mod focused.

It was added to enable in-world crafting of liquids from crushing things with piston.
Vegetable Oil is specifically mentioned.
<https://github.com/squeek502/VeganOption/issues/3>
<https://github.com/squeek502/VeganOption/issues/14>

However, the readme only mentions that Potato Starch and Wheat Flour is created by piston-crushing in-world.

TODO next: Test the Vegetable Oil recipe. It says to craft together with a pressure plate. Does it actually work, contrary to the "craft together with piston" recipes that didn't? (See bean ir0d).
Actually: Test _all_ recipes according to the readme.
