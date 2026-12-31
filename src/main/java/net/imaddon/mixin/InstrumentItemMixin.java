package net.imaddon.mixin;

import immersive_melodies.item.InstrumentItem;
import immersive_melodies.resources.ClientMelodyManager;
import immersive_melodies.resources.Track;
import net.imaddon.AutoTrack;
import net.imaddon.ImAddon;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Якщо гравець сам не вибрав доріжки, інструмент адона бере свою. */
@Mixin(value = InstrumentItem.class, remap = false)
public abstract class InstrumentItemMixin {
    @Inject(method = "getEnabledTracks", at = @At("RETURN"), cancellable = true, remap = false)
    private void imaddon$auto(ItemStack stack, CallbackInfoReturnable<List<Integer>> cir) {
        if (!cir.getReturnValue().isEmpty()) return;
        String id = ImAddon.idOf(this);
        if (id == null) return;

        List<String> names = new ArrayList<>();
        for (Track track : ClientMelodyManager.getMelody(InstrumentItem.getMelody(stack)).getTracks()) {
            names.add(track.getName());
        }
        List<Integer> picked = AutoTrack.pick(id, names);
        if (!picked.isEmpty()) cir.setReturnValue(picked);
    }
}
