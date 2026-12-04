package dev.leivur.traderollfinder.gui;

import dev.leivur.traderollfinder.RerollFinder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * Small button added to the merchant trade screen (chat can't be opened
 * there, so this is the only way to reach the mod's commands while
 * trading). Opens the enchantment picker when idle; while a search is
 * running, clicking it again just stops the search in place.
 */
public class RerollButton extends AbstractButton {

    public static final int WIDTH = 20;
    public static final int HEIGHT = 20;

    private final MerchantScreen screen;
    private Component tooltipText;

    public RerollButton(int x, int y, MerchantScreen screen) {
        super(x, y, WIDTH, HEIGHT, Component.empty());
        this.screen = screen;
        refreshState();
    }

    private void refreshState() {
        if (RerollFinder.isSearching()) {
            setMessage(Component.literal("X").withStyle(ChatFormatting.RED));
            tooltipText = Component.translatable("gui.trade_cycling_finder.button.stop");
        } else {
            setMessage(Component.literal("?").withStyle(ChatFormatting.AQUA));
            tooltipText = Component.translatable("gui.trade_cycling_finder.button.open");
        }
    }

    @Override
    public void onPress(InputWithModifiers inputWithModifiers) {
        if (RerollFinder.isSearching()) {
            RerollFinder.stop();
        } else {
            Minecraft.getInstance().setScreenAndShow(new EnchantRerollScreen(screen));
        }
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        refreshState();
        var palette = dev.leivur.ui.theme.ThemeRegistry.current().palette();
        int bg = (RerollFinder.isSearching() ? palette.negative() : palette.positive()) & 0x00FFFFFF | 0x60000000;
        guiGraphics.fill(getX(), getY(), getX() + WIDTH, getY() + HEIGHT, bg);
        guiGraphics.centeredText(Minecraft.getInstance().font, getMessage(),
                getX() + WIDTH / 2, getY() + (HEIGHT - 8) / 2, 0xFFFFFFFF);
        if (isHovered) {
            guiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font, tooltipText, mouseX, mouseY);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }
}
