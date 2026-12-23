package dev.nora;

import dev.nora.item.NoraItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoraMod implements ModInitializer {
    public static final String MOD_ID = "nora";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        NoraItems.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
            LOGGER.info("N.O.R.A. systems online. Research network initialized.")
        );

        LOGGER.info("N.O.R.A. - Paranormal Research loaded.");
    }
}
