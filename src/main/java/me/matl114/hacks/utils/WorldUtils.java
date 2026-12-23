package me.matl114.hacks.utils;

import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.Getter;
import me.matl114.accessors.access.PendingUpdateManagerAccess;
import me.matl114.hacks.modules.move.PlayerStateManager;
import me.matl114.hacks.modules.task.ServerFeature;
import me.matl114.hacks.utils.world.BlockPredicate;
import me.matl114.utils.ItemStackUtils;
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
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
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
                    // 临时 sequence 是新分配的最大值，撤销它的全部 pending
                    access.restorePendingUpdate(sequence);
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
            // 回退和还原世界期间关闭预测，避免 setBlockState 产生 pending
            access.restorePredictionSequence(currentSequence, false);
            for (var entry : beforePrediction.entrySet()) {
                BlockPos pos = entry.getKey();
                currentStates.put(pos, world.getBlockState(pos));
                world.setBlock(pos, entry.getValue().val(), UPDATE_BLOCK_NO_PHYSICS);
            }
            return predictSequencedAction(action);
        } finally {
            try {
                for (var entry : currentStates.entrySet()) {
                    restorePredictedBlock(
                            world, entry.getKey(), entry.getValue(), currentBlockEntities.get(entry.getKey()));
                }
            } finally {
                access.restorePredictionSequence(currentSequence, currentPendingSequence);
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

    /** 扫描区块，返回 {@code predicate} 命中的位置，按扫描顺序（区段由下到上，区段内 y→z→x）排列。见 {@link #scannChunk(ChunkAccess, BlockPredicate, BiConsumer)}。 */
    public static Map<BlockPos, BlockState> scannChunk(ChunkAccess chunk, BlockPredicate predicate) {
        Map<BlockPos, BlockState> stateMap = new LinkedHashMap<>();
        scannChunk(chunk, predicate, stateMap::put);
        return stateMap;
    }

    /**
     * 按区段扫描区块，对每个命中的位置调用 {@code callback}（区段由下到上，区段内 y→z→x）。
     *
     * <p>{@link BlockPredicate#isType} 用作调色板预筛：区段调色板里没有任何状态满足它时整段跳过（纯空气区段的调色板只有空气）；
     * 全局调色板（IdListPalette）无法预筛，会照常逐格扫描。逐格时先过 isType，再调用 {@link BlockPredicate#test}。
     *
     * <p>传给 {@code test} 的是可变位置，只在本次调用内有效，不要保存；传给 {@code callback} 的是不可变副本。
     */
    public static void scannChunk(
            ChunkAccess chunk, BlockPredicate predicate, BiConsumer<BlockPos, BlockState> callback) {
        ChunkPos chunkPos = chunk.getPos();
        int startX = chunkPos.getMinBlockX();
        int startZ = chunkPos.getMinBlockZ();
        LevelChunkSection[] sections = chunk.getSections();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section == null || !section.maybeHas(predicate::isType)) continue;
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            // 按区段存储顺序（y、z、x）读取，直接读区段避免每格重新定位区段
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!predicate.isType(state)) continue;
                        pos.set(startX + x, baseY + y, startZ + z);
                        if (predicate.test(pos, state)) callback.accept(pos.immutable(), state);
                    }
                }
            }
        }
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
        return getPlayerBlockBreakingSpeedWithCanMineMultiply(player, state, stack, attributeSwap, false);
    }

    /**
     * Same as above; when {@code useEnchantmentLevel} is true (pre-1.21 behavior) the efficiency bonus is
     * read from the enchantment level of {@code stack} and the underwater penalty from the aqua affinity
     * level of the worn armor, instead of the corresponding attributes. The block-break speed attribute
     * still follows {@code attributeSwap}.
     */
    public static float getPlayerBlockBreakingSpeedWithCanMineMultiply(
            Player player, BlockState state, ItemStack stack, boolean attributeSwap, boolean useEnchantmentLevel) {
        AttributeMap attributeContainer = attributeSwap
                ? PlayerStateManager.INSTANCE.getOrCreatePlayerStatus(player).getAttribute()
                : AttributeUtils.getAttributeWith(player, Map.of(EquipmentSlot.MAINHAND, stack));
        return getPlayerBlockBreakingSpeedWithCanMineMultiply(
                attributeContainer,
                state,
                stack,
                player.onGround(),
                player.isEyeInFluid(FluidTags.WATER),
                getHasteLevel(player),
                getMiningFatigueLevel(player),
                useEnchantmentLevel);
    }

    /** 任意护甲带有水下速掘即为 true，与 1.21 以下原版一致（不限头盔）。 */
    public static boolean hasAquaAffinity(Player player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
                    && ItemStackUtils.getEnchantmentLevel(player.getItemBySlot(slot), Enchantments.AQUA_AFFINITY) > 0) {
                return true;
            }
        }
        return false;
    }

    /** 急迫（含潮涌能量）等级，没有时为 empty。 */
    public static OptionalInt getHasteLevel(Player player) {
        return MobEffectUtil.hasDigSpeed(player)
                ? OptionalInt.of(MobEffectUtil.getDigSpeedAmplification(player))
                : OptionalInt.empty();
    }

    /** 挖掘疲劳等级，没有时为 empty。 */
    public static OptionalInt getMiningFatigueLevel(Player player) {
        var effect = player.getEffect(MobEffects.MINING_FATIGUE);
        return effect != null ? OptionalInt.of(effect.getAmplifier()) : OptionalInt.empty();
    }

    public static float getPlayerBlockBreakingSpeedWithCanMineMultiply(
            AttributeMap attributeContainer,
            BlockState state,
            ItemStack stack,
            boolean onGround,
            boolean isWater,
            OptionalInt hasteLevel,
            OptionalInt miningFatigueLevel) {
        return getPlayerBlockBreakingSpeedWithCanMineMultiply(
                attributeContainer, state, stack, onGround, isWater, hasteLevel, miningFatigueLevel, false);
    }

    /**
     * {@code useEnchantmentLevel} 为 true 时，效率读取 {@code stack} 的附魔，水下减速读取本地玩家护甲的水下速掘；
     * 为 false 时两者都读取属性。
     */
    public static float getPlayerBlockBreakingSpeedWithCanMineMultiply(
            AttributeMap attributeContainer,
            BlockState state,
            ItemStack stack,
            boolean onGround,
            boolean isWater,
            OptionalInt hasteLevel,
            OptionalInt miningFatigueLevel,
            boolean useEnchantmentLevel) {
        float f = stack.getDestroySpeed(state);

        if (f > 1.0F) {
            if (useEnchantmentLevel) {
                int efficiency = ItemStackUtils.getEnchantmentLevel(stack, Enchantments.EFFICIENCY);
                if (efficiency > 0) {
                    f += efficiency * efficiency + 1;
                }
            } else {
                f += attributeContainer.getValue(Attributes.MINING_EFFICIENCY);
            }
        }

        if (hasteLevel.isPresent()) {
            f *= 1.0F + (float) (hasteLevel.getAsInt() + 1) * 0.2F;
        }

        if (miningFatigueLevel.isPresent()) {
            float var10000;
            switch (miningFatigueLevel.getAsInt()) {
                case 0 -> var10000 = 0.3F;
                case 1 -> var10000 = 0.09F;
                case 2 -> var10000 = 0.0027F;
                default -> var10000 = 8.1E-4F;
            }

            float g = var10000;
            f *= g;
        }

        f *= (float) attributeContainer.getValue(Attributes.BLOCK_BREAK_SPEED);
        if (isWater) {
            if (useEnchantmentLevel) {
                if (!hasAquaAffinity(mc.player)) {
                    f /= 5.0F;
                }
            } else {
                f *= (float) attributeContainer.getValue(Attributes.SUBMERGED_MINING_SPEED);
            }
        }

        if (!onGround) {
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

    public static float calcBlockBreakingDelta(BlockState state, Player player, ItemStack tool, boolean attributeSwap) {
        var playerBreakSpeed = getPlayerBlockBreakingSpeedWithCanMineMultiply(player, state, tool, attributeSwap);
        return calcBlockBreakingDelta(state, playerBreakSpeed);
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

    public static float calcBlockBreakingDelta(BlockState state, float playerBreakSpeed) {
        float f = state.getBlock().defaultDestroyTime();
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
