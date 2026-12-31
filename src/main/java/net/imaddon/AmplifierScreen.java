package net.imaddon;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Повзунок як у Create: відкривається клацанням, повзунок тягнеться мишею. Розкладка повторює
 * ValueSettingsScreen з Create (код MIT). Текстури беруться з встановленого Create,
 * у мод вони не входять; без Create малюється проста латунна рамка.
 */
public class AmplifierScreen extends Screen {
    private static final int MIN = 50;
    private static final int STEPS = 150;
    private static final int INTERVAL = 25;
    private static final int MARK = 4;
    private static final int BAR = STEPS + 2 + (STEPS / INTERVAL + 1) * MARK;
    private static final ResourceLocation ATLAS =
            ResourceLocation.fromNamespaceAndPath("create", "textures/gui/value_settings.png");

    private final BlockPos pos;
    private final boolean create = ModList.get().isLoaded("create");
    private int value;
    private int left;
    private int top;
    private int labelWidth;
    private boolean sent;

    public AmplifierScreen(BlockPos pos, int range) {
        super(Component.translatable("block.im_addon.amplifier"));
        this.pos = pos;
        this.value = Mth.clamp(range - MIN, 0, STEPS);
    }

    @Override
    protected void init() {
        labelWidth = font.width(label());
        left = (width - (labelWidth + 14 + BAR + 10)) / 2;
        top = (height - 11) / 2;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 40, top + 34, 80, 20).build());
    }

    private Component label() {
        return Component.translatable("im_addon.amplifier.label");
    }

    private int valueX(int column) {
        int x = left + ((Math.max(1, column) - 1) / INTERVAL) * MARK + column + 1;
        x += labelWidth + 18;
        if (column % INTERVAL == 0) x += MARK / 2;
        if (column > 0) x += MARK;
        return x;
    }

    private void set(int column) {
        column = Mth.clamp(column, 0, STEPS);
        if (column == value) return;
        value = column;
        if (create) {
            SoundEvent sound = SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath("create", "scroll_value"));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.15f + 0.35f * value / STEPS, 0.25f));
        }
    }

    private boolean dragging;

    private void pick(double mouseX) {
        int best = 0;
        for (int column = 1; column <= STEPS; column++) {
            if (Math.abs(valueX(column) - mouseX) < Math.abs(valueX(best) - mouseX)) best = column;
        }
        if (hasShiftDown()) best = Math.round(best / (float) INTERVAL) * INTERVAL;
        set(best);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int barStart = left + labelWidth + 18;
        if (button == 0 && mouseY >= top - 4 && mouseY <= top + 15
                && mouseX >= barStart - 6 && mouseX <= barStart + BAR + 6) {
            dragging = true;
            pick(mouseX);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            pick(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        set(value + (int) Math.signum(scrollY) * (hasShiftDown() ? INTERVAL : 1));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void part(GuiGraphics g, int x, int y, int w, int h, int u, int v, int sw, int sh) {
        g.blit(ATLAS, x, y, w, h, u, v, sw, sh, 256, 256);
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h) {
        if (!create) {
            g.fill(x, y, x + w, y + h, 0xFFB08A3E);
            g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF5A4520);
            return;
        }
        part(g, x, y, 4, 4, 65, 9, 4, 4);
        part(g, x + w - 4, y, 4, 4, 70, 9, 4, 4);
        part(g, x, y + h - 4, 4, 4, 65, 19, 4, 4);
        part(g, x + w - 4, y + h - 4, 4, 4, 70, 19, 4, 4);
        part(g, x, y + 4, 3, h - 8, 65, 14, 3, 4);
        part(g, x + w - 3, y + 4, 3, h - 8, 71, 14, 3, 4);
        part(g, x + 4, y, w - 8, 3, 0, 24, w - 8, 3);
        part(g, x + 4, y + h - 3, w - 8, 3, 0, 27, w - 8, 3);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fillGradient(0, 0, width, height, 0x50101010, 0x50101010);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Component tip = Component.translatable("im_addon.amplifier.drag");
        int window = labelWidth + 14 + BAR + 10;
        int background = Math.max(window + 13, Math.max(font.width(title), font.width(tip)) + 10);
        int x = left - 11 - (background - window - 13) / 2;
        int height = 11 + 33;
        if (create) {
            part(g, x, top - 17, background, height, 80, 9, 1, 1);
            part(g, x + 1, top - 18, background - 2, 1, 80, 9, 1, 1);
            part(g, x + 1, top - 17 + height, background - 2, 1, 80, 9, 1, 1);
        } else {
            g.fill(x, top - 18, x + background, top - 16 + height, 0xE0202020);
        }
        g.drawString(font, title, x + (background - font.width(title)) / 2, top - 14, 0xDDDDDD, false);
        g.drawString(font, tip, x + (background - font.width(tip)) / 2, top + 17, 0xDDDDDD, false);

        int barStart = left + labelWidth + 18;
        frame(g, barStart - 4, top - 3, BAR + 8, 16);
        if (create) {
            part(g, barStart - 1, top, BAR + 2, 10, 75, 9, 1, 1);
            part(g, left - 4, top, labelWidth + 8, 11, 0, 31, labelWidth + 8, 11);
            for (int w = 0; w < BAR; w += 248) {
                part(g, barStart + w, top + 1, Math.min(248, BAR - w), 8, 7, 0, Math.min(248, BAR - w), 8);
            }
        } else {
            g.fill(barStart - 1, top, barStart + BAR + 1, top + 10, 0xFF3A2C14);
            g.fill(left - 4, top, left + labelWidth + 4, top + 11, 0xFFD8B46A);
        }
        for (int i = 0; i <= STEPS / INTERVAL; i++) {
            int markX = barStart + i * (MARK + INTERVAL);
            if (create) part(g, markX, top + 1, 7, 8, 0, 0, 7, 8);
            else g.fill(markX + 1, top + 1, markX + 2, top + 9, 0xFFFBDC7D);
        }
        g.drawString(font, label(), left, top + 1, 0x442000, false);
        frame(g, left - 7, top - 3, labelWidth + 14, 16);

        String text = String.valueOf(MIN + value);
        int cursorWidth = (font.width(text) / 2) * 2 + 3;
        int cursorX = valueX(value) - cursorWidth / 2;
        int cursorY = top - 2;
        if (create) {
            part(g, cursorX - 3, cursorY, 3, 14, 0, 9, 3, 14);
            part(g, cursorX, cursorY, cursorWidth, 14, 4, 9, cursorWidth, 14);
            part(g, cursorX + cursorWidth, cursorY, 3, 14, 61, 9, 3, 14);
        } else {
            g.fill(cursorX - 3, cursorY, cursorX + cursorWidth + 3, cursorY + 14, 0xFFE8C878);
        }
        g.drawString(font, text, cursorX + 2, cursorY + 3, 0x442000, false);
    }

    @Override
    public void removed() {
        if (!sent) PacketDistributor.sendToServer(new AmplifierRangePayload(pos, MIN + value));
        sent = true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
