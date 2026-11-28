package dev.leivur.traderollfinder.gui;

import dev.leivur.traderollfinder.RerollFinder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Lets you pick which enchantment/level to search for without touching the
 * chat box (which can't be opened at all while a merchant screen is open).
 * Opened from the small button Trade Reroll Finder adds to the trade GUI.
 */
public class EnchantRerollScreen extends Screen {

    private final Screen parent;
    private EnchantmentSelectList list;
    private EditBox levelField;
    private EditBox maxPriceField;
    private Button startButton;
    private Button stopButton;

    public EnchantRerollScreen(Screen parent) {
        super(Component.translatable("gui.trade_cycling_finder.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Registry<Enchantment> registry = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        int listWidth = Math.min(220, this.width - 20);
        int listX = (this.width - listWidth) / 2;
        int listTop = 28;
        int listBottom = this.height - 64;

        list = new EnchantmentSelectList(this.minecraft, registry, listX, listTop, listWidth, listBottom - listTop, 16, RerollFinder.targetEnchantment);
        this.addRenderableWidget(list);

        int fieldsY = this.height - 54;
        int startLevel = RerollFinder.targetEnchantment != null ? RerollFinder.targetLevel : 1;
        int startMaxPrice = RerollFinder.targetEnchantment != null ? RerollFinder.maxPrice : 64;

        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(listX, fieldsY, 70, 14,
                Component.translatable("gui.trade_cycling_finder.level"), this.font));
        levelField = new EditBox(this.font, listX + 72, fieldsY - 2, 30, 16, Component.translatable("gui.trade_cycling_finder.level"));
        levelField.setMaxLength(2);
        levelField.setValue(String.valueOf(startLevel));
        this.addRenderableWidget(levelField);

        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(listX + 112, fieldsY, 90, 14,
                Component.translatable("gui.trade_cycling_finder.max-price"), this.font));
        maxPriceField = new EditBox(this.font, listX + 195, fieldsY - 2, 25, 16, Component.translatable("gui.trade_cycling_finder.max-price"));
        maxPriceField.setMaxLength(2);
        maxPriceField.setValue(String.valueOf(startMaxPrice));
        this.addRenderableWidget(maxPriceField);

        int buttonY = this.height - 30;
        int buttonWidth = (listWidth - 10) / 2;

        startButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.trade_cycling_finder.start").withStyle(ChatFormatting.GREEN), b -> onStart())
                .bounds(listX, buttonY, buttonWidth, 20)
                .build());

        stopButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.trade_cycling_finder.stop").withStyle(ChatFormatting.RED), b -> {
                    RerollFinder.stop();
                    if (this.minecraft != null) {
                        this.minecraft.setScreenAndShow(parent);
                    }
                })
                .bounds(listX + buttonWidth + 10, buttonY, buttonWidth, 20)
                .build());

        super.init();
    }

    private void onStart() {
        if (list.getSelected() == null) {
            return;
        }
        Holder<Enchantment> enchantment = list.getSelected().enchantment;
        int level = parseIntOr(levelField.getValue(), enchantment.value().getMaxLevel());
        int maxPrice = parseIntOr(maxPriceField.getValue(), 64);

        if (RerollFinder.start(enchantment, level, maxPrice) && this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }

    private static int parseIntOr(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
