package me.matl114.utils;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;

public final class SwingUtils {
    private SwingUtils() {}

    public static void swing(LivingEntity entity, InteractionHand hand) {
        SwingAnimation animation = entity.getItemInHand(hand).getAttackAnimation();
        entity.swing(hand, animation == null ? SwingAnimation.DEFAULT : animation, false);
    }
}
