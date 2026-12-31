package net.imaddon.mixin;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSoundInstance.class)
public interface SoundAccessor {
    @Accessor("attenuation")
    void imaddon$setAttenuation(SoundInstance.Attenuation attenuation);
}
