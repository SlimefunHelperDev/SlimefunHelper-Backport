package me.matl114.mixins.access;

import com.mojang.serialization.Codec;
import java.util.Map;
import me.matl114.accessors.access.EntityPredicateAccess;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPredicate.class)
public interface EntityPredicateAccessorMixin extends EntityPredicateAccess {
    @Override
    @Accessor("parts")
    Map<Codec<? extends EntitySubPredicate>, EntitySubPredicate> parts();
}
