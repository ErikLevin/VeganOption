---
# VeganOption-c7bi
title: Missing item display names for block items (raw translation keys in game)
status: completed
type: bug
priority: high
created_at: 2026-12-07T01:11:59Z
updated_at: 2026-12-08T01:01:57Z
---

Confirmed in client: most block items show their raw translation key (`item.veganoption.<path>`) instead of their display name.

## Cause

In Minecraft 26.2, plain `BlockItem`s resolve their display name from the item's own `item.<ns>.<path>` translation key (`ItemNameBlockItem` was removed in the port). The port commit (e7e0210) only added `item.*` entries for some block items (straw bed, false morel in ru), and lang files have accumulated further gaps. Bundled jute was fixed separately in VeganOption-o612 (commit bffb126) by mirroring the `block.*` value into an `item.*` key in each lang file.

## Gaps

Only blocks registered with a `BlockItem` need an `item.*` key. Of the 27 such blocks (basin, spout, composter, compost, mushroom_compost, spent_compost, encrusted_obsidian, damaged_spruce_log, false_morel, bundled_jute, straw_bed, and the 16 kapok colors), these had no `item.veganoption.<path>` while `block.veganoption.<path>` existed:

- en_us (25): basin, spout, composter, compost, mushroom_compost, spent_compost, encrusted_obsidian, damaged_spruce_log, false_morel, and all 16 kapok colors
- zh_cn (21): basin, composter, compost, encrusted_obsidian, false_morel, and all 16 kapok colors
- ru_ru (19): composter, compost, encrusted_obsidian, and all 16 kapok colors

The following blocks have no `BlockItem` and so correctly need no `item.*` key: jute_plant (its item is jute_seeds), plant_milk, vegetable_oil, black_ink, white_ink, lye_water, soap_solution/fluidsoap_solution, raw_ender, ender_rift, sap_cauldron, syrup_cauldron.

## Fix approach

Same as VeganOption-o612: add `"item.veganoption.<path>"` to each lang file, mirroring the existing `block.veganoption.<path>` value.

## Todos

- [x] en_us: add all 25 missing item entries
- [x] zh_cn: add 21 missing entries
- [x] ru_ru: add 19 missing entries
- [x] Verify every `BlockItem`-backed block resolves an `item.*` key

## Summary of Changes

Added the missing `item.veganoption.<path>` display names to en_us (25), zh_cn (21) and ru_ru (19), each mirroring that file's existing `block.veganoption.<path>` value and placed directly after it, following the same pattern as the bundled jute fix in o612. No Java changes were needed — the problem was purely missing lang keys.

Remaining untranslated: zh_cn has no `block.*` name for damaged_spruce_log, spout, mushroom_compost and spent_compost, and ru_ru also lacks basin, so there was nothing to mirror for those; they fall back to the en_us item names, which now resolve instead of showing raw keys.

Verification: all three files parse as JSON, no keys were removed, no new duplicate keys were introduced, and `hk check` (bun fmt, newlines, trailing whitespace) passes. A programmatic pass confirms all 27 `BlockItem`-backed blocks now have `item.*` keys in en_us, with only the fallback cases above left in zh_cn/ru_ru. Not verified in a running client.

Follow-up filed as VeganOption-uh9w for the related `vowiki` description keys, which are also unreachable for block items.
