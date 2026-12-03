package me.matl114.hacks.modules.resources;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;

/** A SoundInstance whose file mapping does not come from sounds.json. */
@Environment(EnvType.CLIENT)
public final class DirectSoundInstance extends SimpleSoundInstance {
    private final WeighedSoundEvents soundSet;

    public DirectSoundInstance(
            ResourceLocation id,
            SoundSource category,
            float volume,
            float pitch,
            RandomSource random,
            boolean repeat,
            int repeatDelay,
            SoundInstance.Attenuation attenuationType,
            double x,
            double y,
            double z,
            boolean relative,
            boolean streamed,
            boolean preload,
            int attenuationDistance) {
        super(id, category, volume, pitch, random, repeat, repeatDelay, attenuationType, x, y, z, relative);
        this.soundSet = new WeighedSoundEvents(id, null);
        Sound directSound = new Sound(
                id,
                ConstantFloat.of(1.0F),
                ConstantFloat.of(1.0F),
                1,
                Sound.Type.FILE,
                streamed,
                preload,
                attenuationDistance);
        this.soundSet.addSound(directSound);
        this.sound = directSound;
    }

    public static DirectSoundInstance ui(ResourceLocation fileId) {
        ResourceLocation id = Sound.SOUND_LISTER.fileToId(fileId);
        return new DirectSoundInstance(
                id,
                SoundSource.MASTER,
                1.0F,
                1.0F,
                SoundInstance.createUnseededRandom(),
                false,
                0,
                SoundInstance.Attenuation.NONE,
                0.0,
                0.0,
                0.0,
                true,
                false,
                false,
                16);
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager soundManager) {
        this.sound = soundSet.getSound(random);
        return soundSet;
    }
}
