package net.imaddon;

import immersive_melodies.client.MelodyProgress;
import immersive_melodies.client.animation.accessors.ModelAccessor;
import immersive_melodies.client.animation.animators.Animator;
import net.minecraft.world.entity.Entity;

/** Руки розтягують і стискають міхи. */
public class AccordionAnimator implements Animator {
    @Override
    public <T extends Entity> void setAngles(ModelAccessor<T> accessor, MelodyProgress progress, float time) {
        float spread = (float) Math.sin(time * 0.2f) * 0.2f * Math.min(1.0f, progress.getCurrentVolume());
        accessor.leftArmPitch(-0.9f);
        accessor.leftArmYaw(0.2f + spread);
        accessor.leftArmRoll(0.0f);
        accessor.rightArmPitch(-0.9f);
        accessor.rightArmYaw(-0.2f - spread);
        accessor.rightArmRoll(0.0f);
    }
}
