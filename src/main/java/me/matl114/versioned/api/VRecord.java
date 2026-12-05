package me.matl114.versioned.api;

import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.UUID;
import net.minecraft.world.item.component.ResolvableProfile;

public interface VRecord {
    public static UUID getId(GameProfile profile) {
        return profile.getId();
    }

    public static String getName(GameProfile profile) {
        return profile.getName();
    }

    public static PropertyMap getProperties(GameProfile profile) {
        return profile.getProperties();
    }

    public static UUID getGameProfileId(ResolvableProfile profileComponent) {
        return profileComponent.id().orElse(new UUID(0L, 0L));
    }

    public static String getGameProfileName(ResolvableProfile profileComponent) {
        return profileComponent.name().orElse("");
    }

    public static PropertyMap getGameProfileProperties(ResolvableProfile profileComponent) {
        return profileComponent.properties();
    }

    public static ResolvableProfile staticProfile(UUID uuid, String name, PropertyMap properties) {

        GameProfile profile = new GameProfile(uuid, name);
        profile.getProperties().putAll(properties);
        return new ResolvableProfile(profile);
    }

    public static ResolvableProfile dynamicProfile(String name) {
        return new ResolvableProfile(java.util.Optional.of(name), java.util.Optional.empty(), new PropertyMap());
    }

    public static ResolvableProfile withProperty(ResolvableProfile component, PropertyMap properties) {
        PropertyMap copy = new PropertyMap();
        copy.putAll(properties);
        return new ResolvableProfile(component.name(), component.id(), copy);
    }

    public static PropertyMap createProperty(Multimap<String, Property> ppt) {
        PropertyMap properties = new PropertyMap();
        properties.putAll(ppt);
        return properties;
    }

    public static PropertyMap createProperty() {
        return new PropertyMap();
    }
}
