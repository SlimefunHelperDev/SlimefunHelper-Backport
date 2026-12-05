package me.matl114.hacks.modules.render;

import java.util.List;
import me.matl114.events.Event;
import me.matl114.events.RenderListener;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModulePath;
import me.matl114.hacks.utils.config.EntrySet;
import me.matl114.managers.Configs;
import me.matl114.managers.config.ConfigEnum;
import me.matl114.managers.config.EnumRef;
import me.matl114.managers.config.FlagRef;
import me.matl114.managers.config.IntRef;
import me.matl114.managers.config.KeyBindRef;
import me.matl114.managers.config.NBTRef;
import me.matl114.managers.input.MultiKeyBind;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.Shapes;

public class Xray extends BaseModule {
    public static Xray INSTANCE;

    public static final List<Block> ORES = List.of(
            Blocks.COAL_ORE,
            Blocks.DEEPSLATE_COAL_ORE,
            Blocks.IRON_ORE,
            Blocks.DEEPSLATE_IRON_ORE,
            Blocks.GOLD_ORE,
            Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.LAPIS_ORE,
            Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.REDSTONE_ORE,
            Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.DIAMOND_ORE,
            Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.EMERALD_ORE,
            Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.COPPER_ORE,
            Blocks.DEEPSLATE_COPPER_ORE,
            Blocks.NETHER_GOLD_ORE,
            Blocks.NETHER_QUARTZ_ORE,
            Blocks.ANCIENT_DEBRIS);

    private final ModulePath xrayPath = makePath(Configs.RENDER_CONFIG, "xray");

    public Xray() {
        super("Xray");
        bindFlag(enable);
        INSTANCE = this;
    }

    public final FlagRef enable = flagBuilder(xrayPath.addEnable()).build();

    public final KeyBindRef hotkey = moduleEntry(xrayPath.addHotkey(), new MultiKeyBind(), xrayPath.addEnable())
            .build();

    public final NBTRef<EntrySet<Block>> whitelist = builder(xrayPath, EntrySet.<Block>parameter())
            .path(xrayPath.add("whitelist").toPath())
            .defaultValue(new EntrySet<>(BuiltInRegistries.BLOCK, ORES))
            .updateListener(ignored -> refreshIfActive())
            .build();

    public final IntRef opacity = builder(xrayPath.add("opacity"), IntRef.TYPE)
            .defaultValue(25)
            .validator(Configs.intRange(0, 255))
            .updateListener(ignored -> refreshIfActive())
            .build();

    public final EnumRef<FluidOpacity> fluidOpacity = builder(xrayPath.add("fluid-opacity"), FluidOpacity.class)
            .defaultValue(FluidOpacity.Both)
            .updateListener(ignored -> refreshIfActive())
            .build();

    public final FlagRef exposedOnly = builder(xrayPath.add("exposed-only"), Boolean.class)
            .defaultValue(false)
            .updateListener(ignored -> refreshIfActive())
            .build();

    public final FlagRef affectBlockEntities = builder(xrayPath.add("affect-block-entities"), Boolean.class)
            .defaultValue(true)
            .updateListener(ignored -> refreshIfActive())
            .build();

    @Override
    public void registerAll() {
        super.registerAll();
        registerListener(RenderListener.getBlockEntityRenderListener(), this::onBlockEntityRender);
    }

    private void onBlockEntityRender(Event<BlockEntity> event) {
        if (!affectBlockEntities.get() || event.isCancelled()) return;

        BlockEntity blockEntity = event.context();
        Block block = blockEntity.getBlockState().getBlock();
        if (isActive() && opacity.get() == 0 && isBlocked(block, blockEntity.getBlockPos())) {
            event.cancel();
        }
    }

    @Override
    public void onEnableModule() {
        refreshWorldRenderer();
    }

    @Override
    public void onDisableModule() {
        refreshWorldRenderer();
    }

    private void refreshIfActive() {
        if (isActive()) refreshWorldRenderer();
    }

    private void refreshWorldRenderer() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        int sectionX = SectionPos.blockToSectionCoord(client.player.getBlockX());
        int sectionZ = SectionPos.blockToSectionCoord(client.player.getBlockZ());
        int viewDistance = client.options.getEffectiveRenderDistance();
        int minSectionY = client.level.getMinSectionY();
        int maxSectionY = minSectionY + client.level.getSectionsCount() - 1;

        client.levelRenderer.setSectionRangeDirty(
                sectionX - viewDistance,
                minSectionY,
                sectionZ - viewDistance,
                sectionX + viewDistance,
                maxSectionY,
                sectionZ + viewDistance);
        client.levelRenderer.needsUpdate();
    }

    public boolean isBlocked(Block block, BlockPos pos) {
        return !(whitelist.get().list().contains(block) && (!exposedOnly.get() || pos == null || isExposed(pos)));
    }

    private boolean isExposed(BlockPos pos) {
        if (mc.level == null) return false;

        for (Direction direction : Direction.values()) {
            BlockPos adjacentPos = pos.relative(direction);
            BlockState adjacentState = mc.level.getBlockState(adjacentPos);
            if (!adjacentState.isRedstoneConductor(mc.level, adjacentPos)) return true;
        }

        return false;
    }

    public boolean modifyDrawSide(
            BlockState state, BlockAndTintGetter world, BlockPos pos, Direction facing, boolean original) {
        if (!original && !isBlocked(state.getBlock(), pos)) {
            BlockPos adjacentPos = pos.relative(facing);
            BlockState adjacentState = world.getBlockState(adjacentPos);
            return adjacentState.getFaceOcclusionShape(facing.getOpposite()) != Shapes.block()
                    || adjacentState.getBlock() != state.getBlock()
                    || !adjacentState.isRedstoneConductor(world, adjacentPos)
                    || isBlocked(adjacentState.getBlock(), adjacentPos);
        }

        return original;
    }

    public static boolean isXrayActive() {
        return INSTANCE != null && INSTANCE.isActive();
    }

    public static int getAlpha(BlockState state, BlockPos pos) {
        Xray xray = INSTANCE;
        if (xray != null && xray.isActive() && xray.isBlocked(state.getBlock(), pos)) {
            return xray.opacity.get();
        }

        return -1;
    }

    public static int getFluidAlpha(FluidState state, BlockPos pos) {
        Xray xray = INSTANCE;
        if (xray != null
                && xray.isActive()
                && xray.shouldApplyFluidOpacity(state)
                && xray.isBlocked(state.createLegacyBlock().getBlock(), pos)) {
            return xray.opacity.get();
        }

        return -1;
    }

    private boolean shouldApplyFluidOpacity(FluidState state) {
        return switch (fluidOpacity.get()) {
            case None -> false;
            case Water -> state.is(FluidTags.WATER);
            case Lava -> state.is(FluidTags.LAVA);
            case Both -> state.is(FluidTags.WATER) || state.is(FluidTags.LAVA);
        };
    }

    public enum FluidOpacity implements ConfigEnum {
        None,
        Water,
        Lava,
        Both;

        @Override
        public String getConfigEnumType() {
            return "xray_fluid_opacity";
        }
    }
}
