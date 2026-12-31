package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

/** Обидві руки по черзі б'ють паличками. */
public class DrumAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> accessor, MelodyProgress progress, float time) {
        float hit = Math.min(progress.delta(), 200) / 200.0f * progress.getCurrentVolume() * 0.7f;
        boolean left = progress.getCurrentPitch() < 0.5f;
        accessor.leftArmPitch(-0.9f - (left ? hit : 0.0f));
        accessor.leftArmYaw(0.2f);
        accessor.leftArmRoll(0.0f);
        accessor.rightArmPitch(-0.9f - (left ? 0.0f : hit));
        accessor.rightArmYaw(-0.2f);
        accessor.rightArmRoll(0.0f);
    }
}
