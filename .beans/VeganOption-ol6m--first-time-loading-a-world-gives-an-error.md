---
# VeganOption-ol6m
title: First time loading a world gives an error?
status: completed
type: task
priority: normal
created_at: 2026-12-08T00:08:16Z
updated_at: 2026-12-09T20:53:07Z
---

When this mod is enabled, every time when _first_ attempting to load a (single player) world after starting Minecraft, it fails with an error

> Connection Lost
> Invalid player data
> Back to server list

Clicking Back to server list and trying again, it works.

Log file:

```log
[23:56:52] [Server thread/ERROR]: Couldn't place player in world
java.lang.IllegalStateException: [Vegan Option] RecipeManager is only available on the server!
  at knot//squeek.veganoption.helpers.MiscHelper.getRecipeManager(MiscHelper.java:58)
  at knot//squeek.veganoption.content.modifiers.RecipeModifier.convertRecipes(RecipeModifier.java:62)
  at knot//squeek.veganoption.content.recipes.RecipeRegistration.lambda$init$0(RecipeRegistration.java:50)
  at knot//net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.lambda$static$9(ServerLifecycleEvents.java:86)
  at knot//net.minecraft.server.players.PlayerList.handler$bpl000$fabric-lifecycle-events-v1$hookOnPlayerConnect(PlayerList.java:3471)
  at knot//net.minecraft.server.players.PlayerList.placeNewPlayer(PlayerList.java:188)
  at knot//net.minecraft.server.network.config.PrepareSpawnTask$Ready.spawn(PrepareSpawnTask.java:198)
  at knot//net.minecraft.server.network.config.PrepareSpawnTask.spawnPlayer(PrepareSpawnTask.java:91)
  at knot//net.minecraft.server.network.ServerConfigurationPacketListenerImpl.handleConfigurationFinished(ServerConfigurationPacketListenerImpl.java:178)
  at knot//net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket.handle(ServerboundFinishConfigurationPacket.java:22)
  at knot//net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket.handle(ServerboundFinishConfigurationPacket.java:8)
  at knot//net.minecraft.network.PacketProcessor$ListenerAndPacket.handle(PacketProcessor.java:55)
  at knot//net.minecraft.network.PacketProcessor.processQueuedPackets(PacketProcessor.java:38)
  at knot//net.minecraft.server.MinecraftServer.processPacketsAndTick(MinecraftServer.java:1032)
  at knot//net.minecraft.client.server.IntegratedServer.processPacketsAndTick(IntegratedServer.java:107)
  at knot//net.minecraft.server.MinecraftServer.runServer(MinecraftServer.java:773)
  at knot//net.minecraft.server.MinecraftServer.lambda$spin$0(MinecraftServer.java:320)
  at java.base/java.lang.Thread.run(Thread.java:1474)
```

## Investigation

Root cause: `MiscHelper` registers its `SERVER_STARTING` listener from a static initializer, but nothing touches `MiscHelper` before the first server start. The class is first initialized _during_ the first `SERVER_STARTING` dispatch (via `ContentModuleHandler.finishModules()` -> `RelationshipRegistry.addRelationship()`), so the newly registered listener is not part of that dispatch. `currentServer` therefore stays null until a later server start, which is why the second world load works and all loads after it keep working.

Fix: don't cache a global server. `SYNC_DATA_PACK_CONTENTS` hands us the joining `ServerPlayer`, whose level gives the live server, so pass `player.level().getServer()` into `convertRecipes` and use `server.getRecipeManager()` directly.

- [x] Remove `currentServer`/`getRecipeManager()` from MiscHelper
- [x] Pass the server into RecipeModifier.convertRecipes
- [x] Build (`./gradlew build`)

## Summary of Changes

- Removed the `currentServer` static field, its `SERVER_STARTING`/`SERVER_STOPPED` registrations, and `MiscHelper.getRecipeManager()`. No server instance is cached globally any more, so class-initialization order can no longer leave it null.
- `RecipeModifier.convertRecipes` now takes the `MinecraftServer` to read recipes from.
- `RecipeRegistration` passes the server of the player that `SYNC_DATA_PACK_CONTENTS` provides (`player.level().getServer()`) and no longer needs the null guard, since in Fabric API 0.161.1 that event is only fired from `PlayerList` with a real `ServerPlayer`.
- Recipe conversion still runs on data pack sync/reload only, i.e. server-side, as before.

Verified with `./gradlew build`. Not reproduced in-game: reproducing needs the first world load of a dev client, which was not exercised here.
