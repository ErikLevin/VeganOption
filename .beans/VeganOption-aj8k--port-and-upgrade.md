---
# VeganOption-aj8k
title: Port and upgrade
status: completed
type: feature
priority: normal
created_at: 2026-12-05T22:09:30Z
updated_at: 2026-12-06T03:22:39Z
---

## Port the mod to Fabric

The project currently uses the "Forge" mod loader.

Port it to use the Fabric mod loader instead.
Remove support for Forge/NeoForge.

Online references:

- Fabric developer documentation: <https://docs.fabricmc.net/develop/>
- Example mod: <https://github.com/FabricMC/fabric-example-mod>

## Support Minecraft version 26.2

If it also supports 26.3, even better. But 26.2 is the priority.

## Use latest versions of things

Use the latest versions of Fabric, Java, Gradle that allows it to support Minecraft version 26.2.
Upgrade from old versions.


## Todos

- [x] Set up Fabric Loom build (MC 26.2, loader 0.20.1, Loom 1.19-SNAPSHOT, Gradle 9.8.2, Java 25)
- [x] Replace mod metadata (fabric.mod.json; remove NeoForge metadata; update pack.mcmeta)
- [x] Port core entrypoints and registries to Fabric
- [x] Port events and mixins
- [x] Port fluids, buckets, and capabilities to Fabric Transfer API
- [x] Port networking
- [x] Port GUI/menu code
- [x] Port loot modifiers
- [x] Update assets/data resources to 26.2 formats
- [x] `./gradlew build` passes
- [x] Verify 26.3 compatibility (bonus) — verified as NOT compatible without further work: MC 26.3 has breaking API changes (LivingEntity.swing, playSound overloads, loot API, LWJGL classpath). Deferred to a follow-up bean

## Summary of Changes

The mod now targets Fabric Loader 0.20.1 on Minecraft 26.2 (Java 25, Gradle 9.8.2, Loom 1.19, Fabric API 0.161.1+26.2). All NeoForge/Forge code, metadata, and build setup were removed.

- Build: `build.gradle`/`settings.gradle` rewritten for Loom; wrapper upgraded; `gradle.properties` retargeted; `mise.toml` pins Java 25; `java/` → `src/main/java`, resources merged into `src/main/resources`.
- Metadata: `fabric.mod.json` (main/client entrypoints, access widener, `minecraft >=26.2 <27`), `veganoption.aw`, `mixins.veganoption.json`; pack.mcmeta updated to 26.2 formats.
- Registries: in-house `DeferredRegister`/`DeferredHolder` shim; block/item ids are applied to `BlockBehaviour.Properties`/`Item.Properties` via a `RegistrationContext` (26.2 requires ids before construction); BlockItems registered into `Item.BY_BLOCK`.
- Fluids: internal `FluidStack`/`FluidTank`/`ModFlowingFluid`/`RawEnderFluid`; Fabric Transfer API boundary in `FluidHelper`; basin and composter storages exposed via FluidStorage/ContainerStorage.
- Events/mixins: piston events via mixins + static listener lists; ItemCrafted replaced by `ResultSlotMixin` + `CraftingModifier`; bubble particle mixin updated.
- Networking: `NetworkHelper` with payload type registration; client/server packet handlers.
- Loot: JSON loot modifiers parsed via codecs at MODIFY_DROPS; recipes ported to 26.2 record-based serialization with three custom serializers; recipe modifiers rebuild Shapeless/ShapedRecipe copies.
- GUI: composter screen/menu rewritten for the 26.2 GUI pipeline.
- Data: 500+ resource files converted (recipe/ → recipe/, tags singular, new item model definitions); missing `forge:` convention tags (dyes, eggs, ingots/iron, nuggets/gold, rods/wooden, glass/colorless, dusts/wood) now shipped in the mod's own datapack.
- Lifecycle: module `finish()` stage deferred to `ServerLifecycleEvents.SERVER_STARTING` because 26.2 binds item components only during resource loading.
- Verified: `./gradlew build` passes and a headless `runServer` boots to "Done" with no errors; 26.3 attempted and NOT compatible without a follow-up pass (bean 3ngb).

Deferred work tracked in beans 3ngb (26.3), vkms (REI/JEI/Jade/wthit integrations), z85c (Fabric datagen), kv9c (basin light, burlap boots on powder snow, brewing JSONs, tint sources, composter item renderer, NBT-precise ingredients).
