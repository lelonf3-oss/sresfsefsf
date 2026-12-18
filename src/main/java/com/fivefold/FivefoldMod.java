package com.fivefold;

import com.fivefold.block.ModBlocks;
import com.fivefold.item.ModItems;
import com.fivefold.lock.ChestCarrying;
import com.fivefold.lock.LockEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FivefoldMod implements ModInitializer {
    public static final String MOD_ID = "fivefold";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FivefoldConfig.load();
        ModBlocks.init();
        ModItems.init();
        LockEvents.register();
        ChestCarrying.register();
        FivefoldCommand.register();
        LOGGER.info("Fivefold loaded.");
    }
}
