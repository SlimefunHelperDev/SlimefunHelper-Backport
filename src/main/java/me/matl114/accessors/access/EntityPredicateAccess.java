package me.matl114.accessors.access;

import com.mojang.serialization.Codec;
import java.util.Map;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;

public interface EntityPredicateAccess {
    static EntityPredicateAccess of(EntityPredicate predicate) {
        return (EntityPredicateAccess) (Object) predicate;
    }

    Map<Codec<? extends EntitySubPredicate>, EntitySubPredicate> parts();
}
