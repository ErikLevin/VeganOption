---
# VeganOption-uh9w
title: Block item usage/crafting descriptions are unreachable after the 26.2 port
status: todo
type: bug
priority: low
created_at: 2026-12-08T00:34:15Z
updated_at: 2026-12-09T21:04:06Z
parent: VeganOption-ywbp
blocking:
  - VeganOption-vkms
---

Usage/crafting descriptions for block items no longer appear in game.

`DescriptionRegistry` builds its lookup keys from `stack.getItem().getDescriptionId()` plus `.vowiki.usage` / `.vowiki.crafting`. In 26.2 a plain `BlockItem` reports the _item_ description id (`item.veganoption.<path>`), but the lang files only carry those description keys under `block.veganoption.<path>`.

Currently unreachable for block items (en_us; zh_cn and ru_ru have the same shape):

- basin, composter, mushroom_compost, encrusted_obsidian — `vowiki.usage`
- bundled_jute — `vowiki.usage`
- compost, false_morel — `vowiki.crafting` and `vowiki.usage`

Effect: those items show no description line in the description GUI even though the text exists in the lang files. Note `block.veganoption.kapok.vowiki.usage` is a shared blurb rather than a per-block key, so it is unrelated (and already unused).

## Possible fixes

1. Rename the description keys to `item.veganoption.<path>.vowiki.*` for the affected block items, and update any `{block.veganoption.<path>.vowiki.*}` placeholders that reference them.
2. Or make `DescriptionRegistry` fall back to the block's description id when the item is a `BlockItem` and the item key is absent.

Option 1 matches the post-port convention of one key per item and keeps the registry simple; option 2 avoids touching lang data for every locale.

Found while fixing VeganOption-c7bi.
