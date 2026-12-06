accessWidener v2 official
# Referenced in PistonMovingBlockEntityMixin#veganoption$onTick
accessible field net/minecraft/world/level/block/piston/PistonMovingBlockEntity progress F
# Referenced in BottleModifier#tryBottleFluid
accessible method net/minecraft/world/item/Item getPlayerPOVHitResult (Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/ClipContext$Fluid;)Lnet/minecraft/world/phys/BlockHitResult;
# Referenced in RawEnderFluid#getNewLiquid
accessible method net/minecraft/world/level/material/FlowingFluid isSourceBlockOfThisType (Lnet/minecraft/world/level/material/FluidState;)Z
accessible method net/minecraft/world/level/material/FlowingFluid canPassThroughWall (Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
# Referenced in Syrup#finish; CauldronInteraction.Dispatcher#put is package-private
accessible method net/minecraft/core/cauldron/CauldronInteraction$Dispatcher put (Lnet/minecraft/world/item/Item;Lnet/minecraft/core/cauldron/CauldronInteraction;)V
# Referenced in Syrup#registerInteractionDispatcher; custom cauldron interaction dispatchers must be registered
# in CauldronInteractions' ID mapper because LayeredCauldronBlock serializes its dispatcher by name
accessible field net/minecraft/core/cauldron/CauldronInteractions ID_MAPPER Lnet/minecraft/util/ExtraCodecs$LateBoundIdMapper;
