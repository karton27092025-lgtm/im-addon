package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

/** Обидві руки б'ють перед собою, рухаючись слідом за висотою ноти. */
public class MalletAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> accessor, MelodyProgress progress, float time) {
        float lift = Math.min(progress.delta(), 200) / 200.0f * progress.getCurrentVolume() * 0.5f;
        float side = (progress.getCurrentPitch() - 0.5f) * 0.6f;
        boolean left = progress.getCurrentPitch() < 0.5f;

        accessor.leftArmPitch(-1.0f - (left ? lift : 0.0f));
        accessor.leftArmYaw(0.3f + side);
        accessor.leftArmRoll(0.0f);
        accessor.rightArmPitch(-1.0f - (left ? 0.0f : lift));
        accessor.rightArmYaw(-0.3f + side);
        accessor.rightArmRoll(0.0f);
    }
}
