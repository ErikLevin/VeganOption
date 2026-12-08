---
# VeganOption-o612
title: Wrong display name for Bundled Jute
status: completed
type: bug
priority: normal
created_at: 2026-12-06T03:42:31Z
updated_at: 2026-12-07T00:53:18Z
---

In game, the item shows the raw name "item.veganoption.bundled_jute".
The pretty-name should be "Bundled Jute".

## Summary of Changes

Added the missing `item.veganoption.bundled_jute` display name to all three lang files (en_us, zh_cn, ru_ru), mirroring each file's existing `block.veganoption.bundled_jute` value. In 26.2, plain `BlockItem`s resolve their name from the item's own `item.*` translation key (ItemNameBlockItem was removed; same convention as the straw bed and false morel entries added during the port), and bundled jute was missed in the port.

Note: The same problem exists for many other blocks. Follow-up bean c7bi handles the rest.
