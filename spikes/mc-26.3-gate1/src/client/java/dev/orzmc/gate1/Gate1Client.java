package dev.orzmc.gate1;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Gate1Client implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("OrzMC3D-Gate1");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[OrzMC3D-Gate1] Fabric 26.3 client entrypoint loaded");
        ClientLifecycleEvents.CLIENT_STARTED.register(ModelCaptureProbe::run);
    }
}
