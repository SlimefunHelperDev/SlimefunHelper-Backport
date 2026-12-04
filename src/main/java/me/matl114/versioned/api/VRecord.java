package me.matl114.versioned.api;

import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.UUID;
import net.minecraft.component.type.ProfileComponent;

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

    public static UUID getGameProfileId(ProfileComponent profileComponent) {
        return profileComponent.uuid().orElse(new UUID(0L, 0L));
    }

    public static String getGameProfileName(ProfileComponent profileComponent) {
        return profileComponent.name().orElse("");
    }

    public static PropertyMap getGameProfileProperties(ProfileComponent profileComponent) {
        return profileComponent.properties();
    }

    public static ProfileComponent staticProfile(UUID uuid, String name, PropertyMap properties) {

        GameProfile profile = new GameProfile(uuid, name);
        profile.getProperties().putAll(properties);
        return new ProfileComponent(profile);
    }

    public static ProfileComponent dynamicProfile(String name) {
        return new ProfileComponent(java.util.Optional.of(name), java.util.Optional.empty(), new PropertyMap());
    }

    public static ProfileComponent withProperty(ProfileComponent component, PropertyMap properties) {
        PropertyMap copy = new PropertyMap();
        copy.putAll(properties);
        return new ProfileComponent(component.name(), component.uuid(), copy);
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
