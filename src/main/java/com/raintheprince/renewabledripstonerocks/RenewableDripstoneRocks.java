package com.raintheprince.renewabledripstonerocks;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenewableDripstoneRocks implements ModInitializer {
    public static final String MOD_ID = "renewable-dripstone-rocks";  // must match your fabric.mod.json id
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Renewable Dripstone Rocks mod initialized");
    }
}