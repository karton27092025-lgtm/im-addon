package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

public class MalletAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> a, MelodyProgress p, float time) {
        float hit = Math.min(p.delta(), 200L) / 200.0f * p.getCurrentVolume() * 0.5f;
        float yaw = (p.getCurrentPitch() - 0.5f) * 0.6f;
        boolean left = p.getCurrentPitch() < 0.5f;
        a.leftArmPitch(-1.0f - (left ? hit : 0)); a.leftArmYaw(0.3f + yaw); a.leftArmRoll(0);
        a.rightArmPitch(-1.0f - (left ? 0 : hit)); a.rightArmYaw(-0.3f + yaw); a.rightArmRoll(0);
    }
}
