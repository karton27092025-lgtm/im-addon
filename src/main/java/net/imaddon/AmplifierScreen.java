package net.imaddon;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class AmplifierScreen extends Screen {
    private final BlockPos pos;
    private int range;

    public AmplifierScreen(BlockPos pos, int range) {
        super(Component.translatable("block.im_addon.amplifier"));
        this.pos = pos;
        this.range = range;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addRenderableWidget(new AbstractSliderButton(x, height / 2 - 20, 200, 20, Component.empty(), (range - 50) / 150.0) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("im_addon.amplifier.range", range));
            }

            @Override
            protected void applyValue() {
                range = 50 + (int) Math.round(value * 150);
            }
        });
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x + 50, height / 2 + 10, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFF);
    }

    @Override
    public void removed() {
        PacketDistributor.sendToServer(new AmplifierRangePayload(pos, range));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
