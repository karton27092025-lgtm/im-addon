package net.imaddon.mixin;

import immersive_melodies.client.sound.SoundManagerImpl;
import net.imaddon.Stage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SoundManagerImpl.class, remap = false)
public abstract class SoundManagerMixin {
    @Inject(method = "audible", at = @At("RETURN"), cancellable = true, remap = false)
    private void imaddon$audible(Entity entity, CallbackInfoReturnable<Boolean> info) {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (!info.getReturnValueZ() && camera != null && camera.distanceTo(entity) < Stage.range(entity)) {
            info.setReturnValue(true);
        }
    }
}
