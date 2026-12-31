package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

public class AccordionAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> a, MelodyProgress p, float time) {
        float s = (float) Math.sin(time * 0.2f) * 0.2f * Math.min(1.0f, p.getCurrentVolume());
        a.leftArmPitch(-0.9f); a.leftArmYaw(0.2f + s); a.leftArmRoll(0);
        a.rightArmPitch(-0.9f); a.rightArmYaw(-0.2f - s); a.rightArmRoll(0);
    }
}
