---
# VeganOption-vkms
title: Restore recipe/tooltip viewer and info integrations (REI, JEI, Jade, wthit)
status: todo
type: feature
priority: deferred
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-06T04:04:52Z
---

The old `integration/` directory (REI, JEI, Jade, wthit plugins) was removed during the Fabric port (bean aj8k). Reintroduce these integrations against their current Fabric APIs:

- REI description/category registration (`DescriptionRegistry.registerAllDescriptions` is currently uncalled)
- JEI recipe + relationship (in-game wiki) info
- Jade/wthit block/entity tooltips
- Also re-register crafting-info wiki entries that the removed REI description maker used to provide
