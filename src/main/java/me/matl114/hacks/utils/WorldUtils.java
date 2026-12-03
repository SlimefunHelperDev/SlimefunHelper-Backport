package me.matl114.hacks.utils;

import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.Getter;
import me.matl114.accessors.access.PendingUpdateManagerAccess;
import me.matl114.hacks.modules.move.PlayerStateManager;
import me.matl114.hacks.modules.task.ServerFeature;
import me.matl114.utils.collections.IndexEntry;
import me.matl114.versioned.api.VRecord;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;

/** Client-world helpers for prediction, waypoints, chunk data, block breaking, and spawn checks. */
public class WorldUtils {
    private static final Minecraft mc = Minecraft.getInstance();

    /** Flags used to restore predicted block states without physics updates. */
    public static final int UPDATE_BLOCK_NO_PHYSICS = 2 | 16 | 512;

    /**
     * Runs {@code action} under a temporary pending-update sequence and returns positions whose
     * resulting state differs from the recorded pending state, mapped to the predicted state. The
     * pending sequence and changed blocks are restored before return; the action must not destroy
     * or replace existing block entities.
     */
    public static Map<BlockPos, BlockState> predictSequencedAction(Runnable action) {
        ClientLevel world = mc.level;
        var manager = world.getBlockStatePredictionHandler();
        PendingUpdateManagerAccess access = PendingUpdateManagerAccess.of(manager);
        int previousSequence = manager.currentSequence();
        boolean previousPendingSequence = manager.isPredicting();
        Map<BlockPos, IndexEntry<BlockState>> originalPending = access.getPendingBlockStates(Integer.MIN_VALUE);
        int sequence = manager.startPredicting().currentSequence();
        Map<BlockPos, BlockState> predictedStates = new HashMap<>();
        try {
            action.run();
        } finally {
            try {
                Map<BlockPos, IndexEntry<BlockState>> pendingStates = access.getPendingBlockStates(sequence);
                for (var entry : pendingStates.entrySet()) {
                    BlockPos pos = entry.getKey();
                    BlockState previousState = entry.getValue().val();
                    BlockState predictedState = world.getBlockState(pos);
                    if (predictedState != previousState) {
                        predictedStates.put(pos, predictedState);
                        BlockEntity blockEntity = world.getBlockEntity(pos);
                        restorePredictedBlock(world, pos, previousState, blockEntity);
                    }
                }
            } finally {
                try {
                    access.restorePendingUpdate(sequence, originalPending);
                } finally {
                    access.restorePredictionSequence(previousSequence, previousPendingSequence);
                }
            }
        }
        return predictedStates;
    }

    /**
     * Temporarily applies the pending block states recorded for {@code sequence}, predicts
     * {@code action}, and restores block states, block entities, and sequence data before returning
     * the predicted changed positions and states. The action must not destroy or replace existing
     * block entities.
     */
    public static Map<BlockPos, BlockState> predictActionAtSequence(int sequence, Runnable action) {
        ClientLevel world = mc.level;
        var manager = world.getBlockStatePredictionHandler();
        PendingUpdateManagerAccess access = PendingUpdateManagerAccess.of(manager);
        int currentSequence = manager.currentSequence();
        boolean currentPendingSequence = manager.isPredicting();
        Map<BlockPos, IndexEntry<BlockState>> beforePrediction = access.getPendingBlockStates(sequence);
        Map<BlockPos, BlockEntity> currentBlockEntities = captureBlockEntities(world, beforePrediction.keySet());
        Map<BlockPos, BlockState> currentStates = new HashMap<>();
        try {
            for (var entry : beforePrediction.entrySet()) {
                BlockPos pos = entry.getKey();
                currentStates.put(pos, world.getBlockState(pos));
                world.setBlock(pos, entry.getValue().val(), UPDATE_BLOCK_NO_PHYSICS);
            }
            access.restorePendingUpdate(sequence, beforePrediction);
            return predictSequencedAction(action);
        } finally {
            try {
                for (var entry : currentStates.entrySet()) {
                    restorePredictedBlock(
                            world, entry.getKey(), entry.getValue(), currentBlockEntities.get(entry.getKey()));
                }
            } finally {
                try {
                    access.restorePendingUpdate(sequence, beforePrediction);
                } finally {
                    access.restorePredictionSequence(currentSequence, currentPendingSequence);
                }
            }
        }
    }

    private static Map<BlockPos, BlockEntity> captureBlockEntities(ClientLevel world, Collection<BlockPos> positions) {
        Map<BlockPos, BlockEntity> blockEntities = new HashMap<>();
        for (BlockPos pos : positions) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity != null) {
                blockEntities.put(pos.immutable(), blockEntity);
            }
        }
        return blockEntities;
    }

    private static void restorePredictedBlock(
            ClientLevel world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        world.setBlock(pos, state, UPDATE_BLOCK_NO_PHYSICS);
        if (blockEntity != null
                && blockEntity.isValidBlockState(state)
                && world.getBlockState(pos) == state
                && (blockEntity.isRemoved() || world.getBlockEntity(pos) != blockEntity)) {
            world.removeBlockEntity(pos);
            world.setBlockEntity(blockEntity);
        }
    }

    /** Returns whether the worlds are identical or have the same dimension registry identifier. */
    public static boolean areWorldEquals(ClientLevel world1, ClientLevel world2) {
        return world1 == world2
                || (world1 != null
                        && world2 != null
                        && Objects.equals(
                                world1.dimension().identifier(),
                                world2.dimension().identifier()));
    }

    /** Streams player names from the current network player list. */
    public static Stream<String> getPlayerListNames() {
        return mc.getConnection().getOnlinePlayers().stream()
                .map(PlayerInfo::getProfile)
                .map(VRecord::getName);
    }

    /**
     * Streams names associated with tracked waypoint sources. A UUID source contributes its UUID
     * string and, when online, the corresponding player name; a name source contributes the source
     * name and may also contribute a resolved player name.
     */
    public static Stream<String> getWaypointNames() {

        return getWaypointInternal()
                .map(TrackedWaypoint::id)
                .flatMap(s -> s.map(
                        uid -> {
                            PlayerInfo entry = mc.getConnection().getPlayerInfo(uid);
                            if (entry != null) {
                                return Stream.of(uid.toString(), VRecord.getName(entry.getProfile()));
                            } else {
                                return Stream.of(uid.toString());
                            }
                        },
                        name -> {
                            PlayerInfo entry = mc.getConnection().getPlayerInfo(name);
                            if (entry != null) {
                                return Stream.of(name, VRecord.getName(entry.getProfile()));
                            } else {
                                return Stream.of(name);
                            }
                        }));
    }

    private static Stream<TrackedWaypoint> getWaypointInternal() {
        List<TrackedWaypoint> waypoints = new ArrayList<>();
        mc.getConnection().getWaypointManager().forEachWaypoint(mc.player, waypoints::add);
        return waypoints.stream();
    }

    /** Returns the local player's tracked waypoints translated to this utility's waypoint records. */
    public static Stream<Waypoint> getWaypoints() {
        return getWaypointInternal().map(WorldUtils::translate);
    }

    private static Waypoint translate(TrackedWaypoint s) {
        ByteBuf buf = NetworkUtils.createBytebuf();
        s.write(buf);
        FriendlyByteBuf byteBuf = new FriendlyByteBuf(buf);
        Either<UUID, String> either = byteBuf.readEither(UUIDUtil.STREAM_CODEC, FriendlyByteBuf::readUtf);
        net.minecraft.world.waypoints.Waypoint.Icon config = (net.minecraft.world.waypoints.Waypoint.Icon)
                net.minecraft.world.waypoints.Waypoint.Icon.STREAM_CODEC.decode(byteBuf);
        var configNbt = (CompoundTag) net.minecraft.world.waypoints.Waypoint.Icon.CODEC
                .encodeStart(NbtOps.INSTANCE, config)
                .getOrThrow();
        int varInt = byteBuf.readVarInt();

        WaypointData data =
                switch (varInt) {
                    case 1 ->
                        new WaypointData.Pos(
                                new Vec3(byteBuf.readVarInt(), byteBuf.readVarInt(), byteBuf.readVarInt()));
                    case 2 -> new WaypointData.Chunk(new ChunkPos(byteBuf.readVarInt(), byteBuf.readVarInt()));
                    case 3 -> new WaypointData.Direction(byteBuf.readFloat());
                    default -> WaypointData.EMPTY;
                };
        buf.release();
        return new Waypoint(either, configNbt, data);
    }

    /**
     * Scans the chunk's X/Z bounds and its vertical range through the highest non-empty section,
     * retaining positions accepted by {@code predicate}. The returned map preserves scan order and
     * maps each matching position to its block state.
     */
    public static Map<BlockPos, BlockState> scannChunk(ChunkAccess chunk, BiPredicate<BlockPos, BlockState> predicate) {
        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minY = chunk.getMinY();
        int minZ = chunkPos.getMinBlockZ();
        int maxX = chunkPos.getMaxBlockX();
        int section = chunk.getHighestFilledSectionIndex();
        int maxY = section == -1
                ? chunk.getMinY()
                : SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(section + 1));
        int maxZ = chunkPos.getMaxBlockZ();
        Map<BlockPos, BlockState> stateMap = new LinkedHashMap<>();

        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = chunk.getBlockState(pos);
                    if (!predicate.test(pos, state)) continue;
                    stateMap.put(pos, state);
                }

        return stateMap;
    }

    /**
     * Finds the first tracked waypoint whose display name matches {@code lookup}, case-insensitively.
     * If the lookup resolves to an online player, its UUID is also tried; returns {@code null} if
     * no waypoint matches.
     */
    public static Waypoint getWaypoint(String lookup) {
        String optionalUid;
        PlayerInfo entry = mc.getConnection().getPlayerInfo(lookup);
        if (entry != null) {
            optionalUid = VRecord.getId(entry.getProfile()).toString();
        } else {
            optionalUid = null;
        }
        return getWaypoints()
                .filter(s -> lookup.equalsIgnoreCase(s.getDisplayName())
                        || (optionalUid != null && optionalUid.equalsIgnoreCase(s.getDisplayName())))
                .findFirst()
                .orElse(null);
    }

    /**
     * Calculates the player's per-tick block-breaking delta before hardness division. Applies the
     * tool speed, mining efficiency, haste/fatigue, block-break speed, submerged speed, and airborne
     * penalties; {@code attributeSwap} selects the cached attribute snapshot instead of recalculating
     * attributes with the supplied tool.
     */
    public static float getPlayerBlockBreakingSpeedWithCanMineMultiply(
            Player player, BlockState state, ItemStack stack, boolean attributeSwap) {
        float f = stack.getDestroySpeed(state);
        AttributeMap attributeContainer = attributeSwap
                ? PlayerStateManager.INSTANCE.getOrCreatePlayerStatus(player).getAttribute()
                : AttributeUtils.getAttributeWith(player, Map.of(EquipmentSlot.MAINHAND, stack));
        if (f > 1.0F) {
            f += attributeContainer.getValue(Attributes.MINING_EFFICIENCY);
        }

        if (MobEffectUtil.hasDigSpeed(player)) {
            f *= 1.0F + (float) (MobEffectUtil.getDigSpeedAmplification(player) + 1) * 0.2F;
        }

        if (player.hasEffect(MobEffects.MINING_FATIGUE)) {
            float var10000;
            switch (player.getEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
                case 0 -> var10000 = 0.3F;
                case 1 -> var10000 = 0.09F;
                case 2 -> var10000 = 0.0027F;
                default -> var10000 = 8.1E-4F;
            }

            float g = var10000;
            f *= g;
        }

        f *= (float) attributeContainer.getValue(Attributes.BLOCK_BREAK_SPEED);
        if (player.isEyeInFluid(FluidTags.WATER)) {
            f *= (float) attributeContainer.getValue(Attributes.SUBMERGED_MINING_SPEED);
        }

        if (!player.onGround()) {
            f /= 5.0F;
        }
        int i = canToolHarvest(state, stack) ? 30 : 100;
        return f / i;
    }

    /** Calculates the local player's block-breaking delta using their current main-hand stack. */
    public static float calcBlockBreakingDelta(BlockState state, BlockGetter world, BlockPos pos) {
        return calcBlockBreakingDelta(state, world, pos, mc.player, mc.player.getMainHandItem());
    }

    /** Calculates block-breaking delta for the player/tool pair using the configured attribute-swap option. */
    public static float calcBlockBreakingDelta(
            BlockState state, BlockGetter world, BlockPos pos, Player player, ItemStack tool) {
        return calcBlockBreakingDelta(state, world, pos, player, tool, ServerFeature.INSTANCE.attributeSwap.get());
    }

    /** Calculates block-breaking delta for the player/tool pair using the selected attribute source. */
    public static float calcBlockBreakingDelta(
            BlockState state, BlockGetter world, BlockPos pos, Player player, ItemStack tool, boolean attributeSwap) {
        var playerBreakSpeed = getPlayerBlockBreakingSpeedWithCanMineMultiply(player, state, tool, attributeSwap);
        return calcBlockBreakingDelta(state, world, pos, playerBreakSpeed);
    }

    /** Returns zero for unbreakable hardness ({@code -1}); otherwise returns speed divided by hardness. */
    public static float calcBlockBreakingDelta(
            BlockState state, BlockGetter world, BlockPos pos, float playerBreakSpeed) {
        float f = state.getDestroySpeed(world, pos);
        if (f == -1.0F) {
            return 0.0F;
        } else {
            return playerBreakSpeed / f;
        }
    }

    private static boolean canToolHarvest(BlockState state, ItemStack stack) {
        return !state.requiresCorrectToolForDrops() || stack.isCorrectToolForDrops(state);
    }

    /** Converts block coordinates to chunk coordinates and checks whether that client-world chunk is loaded. */
    public static boolean isServerChunkLoaded(BlockPos pos) {
        return isServerChunkLoaded(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    /** Converts block X/Z coordinates to chunk coordinates and checks whether that client-world chunk is loaded. */
    public static boolean isServerPosLoaded(int blockPosX, int blockPosZ) {

        return isServerChunkLoaded(
                SectionPos.blockToSectionCoord(blockPosX), SectionPos.blockToSectionCoord(blockPosZ));
    }

    /** Alias for {@link #isChunkLoaded(int, int)} using chunk coordinates. */
    public static boolean isServerChunkLoaded(int chunkX, int chunkZ) {
        return isChunkLoaded(chunkX, chunkZ);
    }

    /** Converts the block position to chunk coordinates and tests the current client world. */
    public static boolean isChunkLoaded(BlockPos pos) {
        return isChunkLoaded(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    /** Returns whether the current client world's chunk manager has the specified chunk loaded. */
    public static boolean isChunkLoaded(int chunkX, int chunkZ) {
        return mc.level.getChunkSource().hasChunk(chunkX, chunkZ);
    }

    /**
     * Tests whether a water source could be infinite at {@code pos}: at least two horizontal
     * neighbors must be still water, and the block below must be solid or still water.
     */
    public static boolean isInfiniteWater(Level world, BlockPos pos) {
        int stillSourceCount = 0;
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            FluidState neighborFluid = world.getFluidState(pos.relative(direction));
            if (neighborFluid.is(Fluids.WATER) && neighborFluid.isSource()) {
                stillSourceCount++;
            }
        }
        if (stillSourceCount < 2) {
            return false;
        }
        BlockPos downPos = pos.below();
        BlockState downState = world.getBlockState(downPos);
        FluidState downFluid = downState.getFluidState();
        return downState.isSolid() || (downFluid.is(Fluids.WATER) && downFluid.isSource());
    }

    /**
     * Checks the support block, entity spawn box, and vanilla clear-for-spawn rules at {@code pos}
     * and the block above it for the requested entity type.
     */
    public static boolean canEntitySpawnAt(Level world, BlockPos pos, EntityType<?> type) {
        BlockState state = world.getBlockState(pos);
        BlockState upState = world.getBlockState(pos.above());
        BlockState downState = world.getBlockState(pos.below());
        Vec3 spawnerCenter = net.minecraft.world.phys.Vec3.atBottomCenterOf(pos);
        return downState.isValidSpawn(world, pos.below(), type)
                && world.noCollision(type.getSpawnAABB(spawnerCenter.x, spawnerCenter.y, spawnerCenter.z))
                && NaturalSpawner.isValidEmptySpawnBlock(world, pos, state, state.getFluidState(), type)
                && NaturalSpawner.isValidEmptySpawnBlock(world, pos.above(), upState, upState.getFluidState(), type);
    }

    /** A tracked waypoint source, its serialized configuration, and decoded position/direction data. */
    @Getter
    @AllArgsConstructor
    public static class Waypoint {
        /** UUID or source name used to identify the waypoint owner. */
        Either<UUID, String> source;
        /** Waypoint configuration encoded through Minecraft's waypoint config codec. */
        CompoundTag config;
        /** Decoded location, chunk, direction, or empty waypoint payload. */
        WaypointData data;

        /** Returns the UUID string or source name carried by this waypoint. */
        public String getDisplayName() {
            return getSource().map(UUID::toString, Function.identity());
        }
    }

    /** Decoded payload variants for position, chunk, direction, or empty tracked waypoints. */
    public static sealed interface WaypointData
            permits WaypointData.Pos, WaypointData.Chunk, WaypointData.Direction, WaypointData.Empty {
        /** Returns the stable type label used by the decoded waypoint variant. */
        public String getTypeName();

        /** A waypoint at a world-space position. */
        public record Pos(Vec3 pos) implements WaypointData {

            @Override
            public String getTypeName() {
                return "Pos";
            }
        }

        /** A waypoint identifying a chunk. */
        public record Chunk(ChunkPos pos) implements WaypointData {
            @Override
            public String getTypeName() {
                return "Chunk";
            }
        }

        /** A direction-only waypoint carrying its stored azimuth. */
        public record Direction(float azimuth) implements WaypointData {

            @Override
            public String getTypeName() {
                return "Direction";
            }
        }

        /** Waypoint payload type for data values not represented by another variant. */
        public record Empty() implements WaypointData {
            @Override
            public String getTypeName() {
                return "Empty";
            }
        }

        /** Shared empty waypoint payload. */
        public static WaypointData EMPTY = new Empty();
    }
}
