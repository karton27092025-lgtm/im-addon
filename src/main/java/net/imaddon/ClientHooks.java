package net.imaddon;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

final class ClientHooks {
    static void openAmplifier(BlockPos pos, int range) {
        Minecraft.getInstance().setScreen(new AmplifierScreen(pos, range));
    }
}
