---
# VeganOption-kv9c
title: Port deferred gameplay features lost in the Fabric migration
status: todo
type: feature
created_at: 2026-12-06T03:22:09Z
updated_at: 2026-12-06T03:22:09Z
---

Small features that were dropped or approximated during the Fabric port (bean aj8k) and should be re-added:

- Basin auxiliary block entity: emits light based on stored fluid (was `getLightEmission` hook; lava in a basin should glow)
- Burlap boots: walking on powder snow (needs a mixin; currently TODO)
- Brewing: port the NeoForge brewing mixes to data-driven brewing recipe JSONs (doll's eye, proof of suffering, false morel, frozen bubble)
- Item/block tint sources (jute, compost, burlap armor dye): were NeoForge item tints; need data-driven tint sources or client render code
- Composter 3D item renderer (currently a template_chest approximation in the item model JSON)
- Plastic egg contained-item rendering uses the CONTAINED_ITEM data component; verify and complete client-side rendering
