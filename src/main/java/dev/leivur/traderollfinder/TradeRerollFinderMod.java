package dev.leivur.traderollfinder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeRerollFinderMod implements ClientModInitializer {

    public static final String MOD_ID = "trade_reroll_finder";
    public static final Logger LOGGER = LoggerFactory.getLogger("trade_reroll_finder");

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

        LOGGER.info("Trade Reroll Finder initialized.");
    }
}
