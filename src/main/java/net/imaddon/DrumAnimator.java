package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

public class DrumAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> a, MelodyProgress p, float time) {
        float hit = Math.min(p.delta(), 200L) / 200.0f * p.getCurrentVolume() * 0.6f;
        boolean left = p.getCurrentPitch() < 0.5f;
        a.rightArmPitch(-0.8f - (left ? 0 : hit)); a.rightArmYaw(-0.1f); a.rightArmRoll(0);
        a.leftArmPitch(-0.8f - (left ? hit : 0)); a.leftArmYaw((p.getCurrentPitch() - 0.5f) * 0.8f); a.leftArmRoll(0);
    }
}
