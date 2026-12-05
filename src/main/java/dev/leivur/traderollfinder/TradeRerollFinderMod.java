package dev.leivur.traderollfinder;

import dev.leivur.traderollfinder.gui.RerollButton;
import dev.leivur.traderollfinder.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeRerollFinderMod implements ClientModInitializer {

    public static final String MOD_ID = "trade_cycling_finder";
    public static final Logger LOGGER = LoggerFactory.getLogger("trade_cycling_finder");

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("trade_cycling")) {
            // Should never happen: fabric.mod.json hard-depends on it, but
            // fail loudly and safely instead of NoClassDefFoundError-ing later.
            LOGGER.error("Trade Cycling is not loaded! Trade Reroll Finder cannot function without it.");
            return;
        }

        Commands.registerCommands();
        ClientTickEvents.END_CLIENT_TICK.register(client -> RerollFinder.tick());

        // Chat can't be opened while a merchant screen is open, so this is
        // the only way to reach the mod's controls while actually trading.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof MerchantScreen merchantScreen)) {
                return;
            }
            if (!(screen instanceof AbstractContainerScreenAccessor accessor)) {
                return;
            }
            // The player can hide or drag it (Mod Menu, LeivurUI, "Screen buttons").
            dev.leivur.ui.overlay.ScreenButtons.add(screen, "traderollfinder:reroll",
                    net.minecraft.network.chat.Component.translatable("gui.trade_cycling_finder.screen_button"),
                    new RerollButton(0, 0, merchantScreen),
                    () -> new int[]{accessor.getLeftPos() - RerollButton.WIDTH - 4, accessor.getTopPos() + 4});
        });

        LOGGER.info("Trade Reroll Finder initialized.");
    }
}
