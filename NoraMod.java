package dev.nora;

import dev.nora.item.NoraItems;
import dev.nora.item.NoraItemGroups;
import dev.nora.horror.ParanormalEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public class NoraMod implements ModInitializer {
    public static final String MOD_ID = "nora";
    @Override public void onInitialize() {
        NoraItems.register();
        NoraPackets.register();
        NoraItemGroups.register();
        ParanormalEvents.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("nora").then(CommandManager.literal("помощь").executes(context -> {
                context.getSource().sendFeedback(() -> Text.literal("§2[N.O.R.A.] §fОткройте полевой журнал, чтобы выбрать задание и включить его отслеживание."), false);
                return 1;
            })))
        );
        ServerLifecycleEvents.SERVER_STARTED.register(server -> System.out.println("[N.O.R.A.] Система полевого исследования запущена."));
    }
}
