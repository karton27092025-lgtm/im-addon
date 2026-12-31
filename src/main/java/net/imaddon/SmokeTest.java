package net.imaddon;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Only does something when the build server sets IM_ADDON_SMOKE. */
@EventBusSubscriber(modid = ImAddon.ID, value = Dist.CLIENT)
public final class SmokeTest {
    private static boolean done;

    @SubscribeEvent
    public static void onScreen(ScreenEvent.Init.Post event) {
        if (done || System.getenv("IM_ADDON_SMOKE") == null) return;
        done = true;
        try {
            for (String name : new String[]{"immersive_melodies.item.InstrumentItem",
                    "immersive_melodies.client.sound.NoteSoundInstance", "immersive_melodies.client.sound.SoundManagerImpl"}) {
                Class.forName(name, true, SmokeTest.class.getClassLoader());
            }
            System.out.println("IM_ADDON_SMOKE_OK");
        } catch (Throwable e) {
            System.out.println("IM_ADDON_SMOKE_FAIL " + e);
            e.printStackTrace();
        }
        Minecraft.getInstance().stop();
    }
}
