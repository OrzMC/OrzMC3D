package dev.orzmc.gate1;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Gate1Client implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("OrzMC3D-Gate1");
    private static boolean probeStarted;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[OrzMC3D-Gate1] Fabric 26.3 client entrypoint loaded");
        ClientTickEvents.END_CLIENT_TICK.register(Gate1Client::tryStartProbe);
    }

    private static void tryStartProbe(Minecraft client) {
        if (probeStarted) {
            return;
        }

        // CLIENT_STARTED can fire before the asynchronous client resource reload
        // has initialized the block-state model set. Poll readiness on the client
        // thread rather than relying on a fixed delay or probing an incomplete set.
        try {
            client.getModelManager().getBlockStateModelSet();
        } catch (NullPointerException modelsNotReady) {
            return;
        }

        probeStarted = true;
        LOGGER.info("[OrzMC3D-Gate1] Block-state model set is ready; starting probe");
        ModelCaptureProbe.run(client);
    }
}
