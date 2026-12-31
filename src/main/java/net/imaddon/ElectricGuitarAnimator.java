package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

public class ElectricGuitarAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> a, MelodyProgress p, float time) {
        float strum = (1.0f - Math.min(p.delta(), 200L) / 200.0f) * p.getCurrentVolume() * 0.1f;
        a.leftArmPitch(-0.6f - strum); a.leftArmRoll(-0.2f);
        a.leftArmYaw((p.getCurrentPitch() - 0.5f) * 0.8f - 0.5f);
        a.rightArmPitch(-0.75f); a.rightArmYaw(0.1f); a.rightArmRoll(-0.2f);
    }
}
