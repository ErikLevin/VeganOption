---
# VeganOption-3ngb
title: Support Minecraft 26.3
status: todo
type: feature
priority: deferred
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-08T01:18:17Z
---

The Fabric port (bean aj8k) supports MC 26.2 only. MC 26.3 has further breaking API changes that need their own migration pass:

- `LivingEntity.swing` signature changed
- `Level.playSound` overload changes (`DamagedSpruceLogBlock`)
- Loot API changes (`LootRegistration` symbols moved/renamed)
- LWJGL GLFW no longer on the compile classpath (`KeyHelper`)
- `JutePlantBlock`/`StrawBedItem`/misc `cannot find symbol` breakage

To attempt: set minecraft_version=26.3 and fabric_api_version=0.169.0+26.3 in gradle.properties, fix compile errors, run a headless server smoke test, then decide whether to target 26.2+26.3 or just 26.3.
