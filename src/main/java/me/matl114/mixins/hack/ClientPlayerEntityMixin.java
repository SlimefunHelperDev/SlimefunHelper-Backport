package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import java.util.Objects;
import me.matl114.accessors.events.ClientPlayerEntityAccess;
import me.matl114.accessors.hacks.PlayerNoFallStatusAccess;
import me.matl114.events.Event;
import me.matl114.hacks.*;
import me.matl114.hacks.modules.extra.BadPacketsFix;
import me.matl114.hacks.modules.inv.InvExtra;
import me.matl114.hacks.modules.inv.InventoryManager;
import me.matl114.hacks.modules.move.*;
import me.matl114.hacks.modules.render.NoRender;
import me.matl114.hacks.modules.task.DisablerManager;
import me.matl114.hacks.utils.PlayerInputUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayer
        implements PlayerNoFallStatusAccess, ClientPlayerEntityAccess {

    @Unique
    private boolean forceNoFall;

    public boolean isForceNoFall() {
        return forceNoFall;
    }

    public void setForceNoFall(boolean fall) {
        this.forceNoFall = fall;
    }

    public ClientPlayerEntityMixin(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract void clientSideCloseContainer();

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    public abstract void tick();

    @Shadow
    public abstract void move(MoverType movementType, Vec3 movement);

    @Shadow
    protected abstract void sendPosition();

    @Shadow
    public ClientInput input;

    @Shadow
    private boolean wasSprinting;

    @Shadow
    public abstract boolean isShiftKeyDown();

    @Shadow
    public abstract boolean isUsingItem();

    @Shadow
    private boolean startedUsingItem;

    @Shadow
    public abstract void resetPos();

    @Shadow
    private boolean crouching;

    @Shadow
    public abstract boolean isMovingSlowly();

    @Unique
    @Override
    public AbstractContainerMenu getCurrentServerHandler() {
        return InvTasks.getCurrentHandler((LocalPlayer) (AbstractClientPlayer) this);
    }

    @Override
    public float getEffectBlendFactor(Holder<MobEffect> effect, float tickProgress) {
        if (NoRender.INSTANCE.noNausea() && Objects.equals(effect, MobEffects.NAUSEA)) {
            return 0.0F;
        }
        if ((NoRender.INSTANCE.noDarkNess() && Objects.equals(effect, MobEffects.DARKNESS))
                || (NoRender.INSTANCE.noBlindness() && Objects.equals(effect, MobEffects.BLINDNESS))) {
            return 0.0F;
        }
        return super.getEffectBlendFactor(effect, tickProgress);
    }

    @Inject(method = "closeContainer", at = @At(value = "HEAD"), cancellable = true)
    public void closeHandledScreen(CallbackInfo ci) {
        InventoryManager manager = InvTasks.getInventoryManager();
        if (manager != null && InvExtra.INSTANCE.enableKeepInv.get()) {
            // The manager retains the server handler; close only the client screen.
            if (this.minecraft.gui.screen() instanceof AbstractContainerScreen handled
                    && !(handled.getMenu() instanceof InventoryMenu)
                    && !(handled.getMenu() instanceof CreativeModeInventoryScreen.ItemPickerMenu)) {
                this.clientSideCloseContainer();
                ci.cancel();
            }
        }
    }

    @Unique
    public double getAttributeValue(Holder<Attribute> attribute) {
        if (attribute == Attributes.MOVEMENT_SPEED && Flight.INSTANCE.overrideWalkSpeed.get()) {
            return MovTasks.getFlight().getOverridingWalkSpeed();
        }
        return super.getAttributeValue(attribute);
    }

    @ModifyExpressionValue(
            method = "modifyInput",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean noSlowUsingItem(boolean original) {
        if (NoSlowDown.INSTANCE.workNoSlowItemThisTick) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "isSlowDueToUsingItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean noSlowUsingItemDoNotBlockSprint(boolean original) {
        if (NoSlowDown.INSTANCE.workNoSlowItemThisTick) {
            return false;
        }
        return original;
    }

    @WrapOperation(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z"))
    private boolean canStartSprintAddConditionWrapperBecauseOfViaFabricShit(
            LocalPlayer instance, Operation<Boolean> original) {
        if (DisablerManager.INSTANCE.duplicatedSprintFix.get()
                && DisablerManager.INSTANCE.hasAnySprintPacketAlreadyOrPending
                && !PlayerStateManager.INSTANCE.lastSprint) {
            return false;
        }
        // fix viafabric
        boolean v = startedUsingItem;
        if (NoSlowDown.INSTANCE.workNoSlowItemThisTick) {
            startedUsingItem = false;
        }
        PlayerInputUtils.Input playerInput = PlayerInputUtils.of(this.input);
        Vec2 movementVector = this.input.moveVector;
        if (shouldDirectionalSprint()) {
            playerInput
                    .clone()
                    .forward(true)
                    .backward(false)
                    .applyInput(this.input)
                    .syncMovementVector(this.input, 1.0F);
        }
        try {
            return original.call(instance);
        } finally {
            startedUsingItem = v;
            playerInput.applyInput(this.input);
            this.input.moveVector = movementVector;
        }
    }

    @WrapOperation(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;shouldStopRunSprinting()Z"))
    private boolean canStopSprintAddConditionWrapperBecauseOfViaFabricShit(
            LocalPlayer instance, Operation<Boolean> original) {
        // fix viafabric
        boolean v = startedUsingItem;
        if (NoSlowDown.INSTANCE.workNoSlowItemThisTick) {
            startedUsingItem = false;
        }
        PlayerInputUtils.Input playerInput = PlayerInputUtils.of(this.input);
        Vec2 movementVector = this.input.moveVector;
        PlayerInputUtils.Input clone = playerInput.clone();
        if (shouldDirectionalSprint()) {
            clone.forward(true).backward(false);
        }
        clone.applyInput(this.input).syncMovementVector(this.input, 1.0F);
        try {
            return original.call(instance);
        } finally {
            startedUsingItem = v;
            playerInput.applyInput(this.input);
            this.input.moveVector = movementVector;
        }
    }

    @WrapOperation(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;shouldStopSwimSprinting()Z"))
    private boolean canStopSprintSwimAddConditionWrapperBecauseOfViaFabricShit(
            LocalPlayer instance, Operation<Boolean> original) {
        // fix viafabric
        boolean v = startedUsingItem;
        if (NoSlowDown.INSTANCE.workNoSlowItemThisTick) {
            startedUsingItem = false;
        }
        PlayerInputUtils.Input playerInput = PlayerInputUtils.of(this.input);
        Vec2 movementVector = this.input.moveVector;
        PlayerInputUtils.Input clone = playerInput.clone();
        if (shouldDirectionalSprint()) {
            clone.forward(true).backward(false);
        }
        if (NoSlowDown.INSTANCE.shouldNoSlowSneak()) {
            clone.sneak(false);
        }
        clone.applyInput(this.input).syncMovementVector(this.input, 1.0F);
        try {
            return original.call(instance);
        } finally {
            startedUsingItem = v;
            playerInput.applyInput(this.input);
            this.input.moveVector = movementVector;
        }
    }

    @ModifyExpressionValue(
            method = "modifyInput",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isMovingSlowly()Z"))
    private boolean noSlowSneak(boolean original) {
        if (NoSlowDown.INSTANCE.shouldNoSlowSneak()) {
            return false;
        }
        return original;
    }

    @Override
    protected float getBlockSpeedFactor() {
        if (NoSlowDown.INSTANCE.blockSlow.get()) {
            return 1.0f;
        }
        return super.getBlockSpeedFactor();
    }

    @Inject(method = "permissions", at = @At("HEAD"), cancellable = true)
    protected void grantAllClientPermissions(CallbackInfoReturnable<PermissionSet> cir) {
        cir.setReturnValue(PermissionSet.ALL_PERMISSIONS);
    }

    @WrapOperation(
            method = "aiStep",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/player/LocalPlayer;jumpFromGround()V",
                            ordinal = 0))
    public void onCancelJumpAfterToggle(LocalPlayer instance, Operation<Void> original) {}

    // multiply movements timer
    // todo: speeding up with more packets, not big speed (timer speedup

    @Override
    public void travel(Vec3 movementInput) {
        super.travel(movementInput);
        MoveTimer timer = MovTasks.getMoveTimer();
        if (timer.isActive()) {
            for (int i = 0; i < timer.timer.get(); ++i) {
                this.sendPosition();
                super.travel(movementInput);
            }
        }
    }

    @Unique
    private boolean shouldDirectionalSprint() {
        Sprint sprintModule = Sprint.INSTANCE;
        return sprintModule.directionalSprint.get() && sprintModule.enableSprintDirectionalThisTick;
    }

    @ModifyExpressionValue(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z"))
    private boolean allDirectionSprint3(boolean original) {
        if (shouldDirectionalSprint()) {
            return true;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "shouldStopSwimSprinting",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z"))
    private boolean allDirectionSprint4(boolean original) {
        if (shouldDirectionalSprint()) {
            return true;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "handlePortalTransitionEffect",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isAllowedInPortal()Z"))
    private boolean onPortalGui(boolean original) {
        if (ExtraTasks.getClientExtra().portalGui.get()) return true;
        return original;
    }

    // redirection conflict with viafabricplus
    //    @Redirect(method = "tickMovement", at = @At(value = "INVOKE", target =
    // "Lnet/minecraft/client/input/Input;hasForwardMovement()Z"))
    //    private boolean allDirectionSprint(Input instance){
    //        if(legalDirectional.get()){
    //            return true;
    //        }
    //        return instance.hasForwardMovement();
    //    }

    @Unique
    @Override
    public ItemEntity drop(ItemStack stack, boolean throwRandomly, Prediction prediction) {
        if (!stack.isEmpty()
                && this.level().isClientSide()
                && InvTasks.SUPPRESS_DROPITEM_SPAWN.get()
                && !Minecraft.getInstance().isSameThread()) {
            me.matl114.utils.SwingUtils.swing(this, InteractionHand.MAIN_HAND);
            return null;
        } else {
            return super.drop(stack, throwRandomly, prediction);
        }
    }

    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    public void onBlockVelocity(double x, double z, CallbackInfo ci) {
        if (Velocity.INSTANCE.noBlock.get()) {
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "sendChanges",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V",
                            ordinal = 0))
    private void captureInputPacketSendToAvoidIdiotViaFabricPlus(
            ClientPacketListener instance, Packet packet, Operation<Void> original) {
        original.call(instance, packet);
        if (packet instanceof ServerboundPlayerInputPacket inputShit) {
            Event<ServerboundPlayerInputPacket> fakeEvent = new Event<>(inputShit, true, true);
            PlayerStateManager.INSTANCE.onPlayerInput(fakeEvent);
            BadPacketsFix.INSTANCE.onSendInput(fakeEvent);
        }
    }
}
