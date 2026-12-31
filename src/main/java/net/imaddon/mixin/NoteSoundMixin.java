package net.imaddon.mixin;

import immersive_melodies.client.sound.NoteSoundInstance;
import net.imaddon.Stage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoteSoundInstance.class)
public abstract class NoteSoundMixin {
    @Unique
    private Entity imaddon$musician;
    @Unique
    private int imaddon$range;
    @Unique
    private boolean imaddon$muted;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void imaddon$init(SoundEvent sound, SoundSource category, float volume, float pitch, long length, long sustain,
                              Entity entity, boolean listenerRelative, CallbackInfo info) {
        imaddon$musician = entity;
        imaddon$range = Stage.range(entity);
        imaddon$muted = sound.getLocation().getNamespace().equals("im_addon")
                && sound.getLocation().getPath().startsWith("drums.")
                && !Stage.hasDrumKit(entity);
        if (imaddon$range > 0 && !listenerRelative) {
            // distance fade is done in getVolume instead of by the sound engine
            ((SoundAccessor) this).imaddon$setAttenuation(SoundInstance.Attenuation.NONE);
        }
    }

    @Inject(method = "getVolume", at = @At("RETURN"), cancellable = true)
    private void imaddon$volume(CallbackInfoReturnable<Float> info) {
        if (imaddon$muted) {
            info.setReturnValue(0.0f);
            return;
        }
        if (imaddon$range <= 0) return;
        Entity listener = Minecraft.getInstance().getCameraEntity();
        if (listener == null || imaddon$musician == null) return;
        float near = Math.max(0.0f, 1.0f - listener.distanceTo(imaddon$musician) / imaddon$range);
        float boost = 1.0f + imaddon$range / 100.0f;
        info.setReturnValue(Math.min(1.0f, info.getReturnValueF() * boost) * (float) Math.sqrt(near));
    }
}
