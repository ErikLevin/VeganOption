---
# VeganOption-z85c
title: Re-implement data generation on Fabric
status: todo
type: task
priority: low
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-09T21:04:06Z
parent: VeganOption-ywbp
---

The NeoForge datagen suite was removed during the Fabric port (bean aj8k). Re-implement it with the Fabric Data Generation API (fabric-data-generation-api-v1):

- Re-add the recipe builders (`*Builder.java` datagen classes were deleted)
- Port `DataGenProviders.java` to Fabric datagen entrypoints
- Regenerate resource files instead of the hand-converted JSONs
- Restore NBT-precise recipe ingredients approximated during the port (soap solution water-potion check, soap bucket damage check)
