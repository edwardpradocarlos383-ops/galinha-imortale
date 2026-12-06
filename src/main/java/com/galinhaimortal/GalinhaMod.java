package com.galinhaimortal;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class GalinhaMod implements ModInitializer {
    public static final String MOD_ID = "galinhaimortal";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(CarryActionPayload.TYPE, CarryActionPayload.CODEC);

        GalinhaManager.register();
        CarryHandler.register();
        GalinhaCommand.register();
    }
}
