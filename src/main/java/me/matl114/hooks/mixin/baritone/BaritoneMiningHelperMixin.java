package me.matl114.hooks.mixin.baritone;

import baritone.utils.BlockBreakHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Environment(EnvType.CLIENT)
@Mixin(BlockBreakHelper.class)
public abstract class BaritoneMiningHelperMixin {}
