package net.imaddon.mixin;

import immersive_melodies.client.sound.CancelableSoundInstance;
import immersive_melodies.client.sound.SoundManagerImpl;
import net.imaddon.Nearby;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Підсилювач збільшує дальність, а палички звучать лише біля установки. */
@Mixin(value = SoundManagerImpl.class, remap = false)
public abstract class SoundManagerMixin {
    @Inject(method = "audible", at = @At("HEAD"), cancellable = true, remap = false)
    private void imaddon$audible(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        int range = Nearby.amplifierRange(entity);
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (range > 0 && camera != null && camera.distanceTo(entity) < range) cir.setReturnValue(true);
    }

    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void imaddon$needsKit(double x, double y, double z, SoundEvent event, SoundSource category, float volume,
                                  float pitch, long length, long sustain, long delay, Entity entity,
                                  CallbackInfoReturnable<CancelableSoundInstance> cir) {
        var id = event.getLocation();
        if (id.getNamespace().equals("im_addon") && id.getPath().startsWith("drums.") && !Nearby.hasDrumKit(entity)) {
            cir.setReturnValue(() -> {
            });
        }
    }

    // дальність звуку в Minecraft = 32 * гучність
    @ModifyVariable(method = "playSound", at = @At("HEAD"), ordinal = 0, argsOnly = true, remap = false)
    private float imaddon$volume(float volume, double x, double y, double z, SoundEvent event, SoundSource category,
                                 float original, float pitch, long length, long sustain, long delay, Entity entity) {
        int range = Nearby.amplifierRange(entity);
        return range > 0 ? Math.max(volume, range / 32.0f) : volume;
    }
}
