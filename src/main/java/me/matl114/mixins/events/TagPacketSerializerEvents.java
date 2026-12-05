package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.Map;
import me.matl114.events.Event;
import me.matl114.events.Listener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(TagNetworkSerialization.class)
public abstract class TagPacketSerializerEvents {
    @WrapOperation(
            method = "deserializeTagsFromNetwork",
            at =
                    @At(
                            value = "NEW",
                            target =
                                    "(Lnet/minecraft/resources/ResourceKey;Ljava/util/Map;)Lnet/minecraft/tags/TagLoader$LoadResult;"))
    private static <T> TagLoader.LoadResult<T> onRegistryTagLoad(
            ResourceKey<T> key, Map<TagKey<T>, List<Holder<T>>> tags, Operation<TagLoader.LoadResult<T>> original) {
        Map<TagKey<T>, List<Holder<T>>> tagMap = tags;
        Event<Map<TagKey<T>, List<Holder<T>>>> event = new Event<>(tagMap, false, true, key);
        Listener.getRegistryTagKeyReload().handleValue((Event) event);
        return original.call(key, event.context);
    }
}
