---
# VeganOption-c7bi
title: Missing item display names for block items (raw translation keys in game)
status: todo
type: bug
priority: high
created_at: 2026-12-07T01:11:59Z
updated_at: 2026-12-08T00:02:41Z
---

Confirmed in client: most block items show their raw translation key (`item.veganoption.<path>`) instead of their display name.

## Cause

In Minecraft 26.2, plain `BlockItem`s resolve their display name from the item's own `item.<ns>.<path>` translation key (`ItemNameBlockItem` was removed in the port). The port commit (e7e0210) only added `item.*` entries for some block items (straw bed, false_morel in ru), and lang files have accumulated further gaps. Bundled jute was fixed separately in VeganOption-o612 (commit bffb126) by mirroring the `block.*` value into an `item.*` key in each lang file.

## Gaps (paths missing `item.veganoption.<path>` while `block.veganoption.<path>` exists)

- en_us (24): basin, encrusted_obsidian, damaged_spruce_log, spout, composter, compost, mushroom_compost, spent_compost, false_morel, and all 16 kapok colors (white/orange/magenta/light_blue/yellow/lime/pink/gray/light_gray/cyan/purple/blue/brown/green/black)
- zh_cn (20): basin, encrusted_obsidian, composter, compost, false_morel, all 16 kapok colors
- ru_ru (18): encrusted_obsidian, composter, compost, all 16 kapok colors

Note: zh_cn and ru_ru already have item keys for several blocks that en_us lacks (damaged_spruce_log, spout, mushroom_compost, spent_compost, basin, false_morel) — translators patched some ad hoc; en_us is the base file and needs the most.

## Fix approach

Same as VeganOption-o612: add `"item.veganoption.<path>"` to each lang file, mirroring the existing `block.veganoption.<path>` value (translations for en_us; keep existing translations' terminology for zh/ru, e.g. kapok block names minus "Block" suffix for item form, matching how zh/ru already handle straw bed).

## Todos

- [ ] en_us: add all 24 missing item entries
- [ ] zh_cn: add 20 missing entries
- [ ] ru_ru: add 18 missing entries
- [ ] Verify in client that all block items show proper names
