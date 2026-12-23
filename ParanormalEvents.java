package dev.nora.horror;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Атмосферные радиопомехи без создания существ и сущностей. */
public final class ParanormalEvents {
    private static final Map<UUID, Long> LAST_SIGNAL_DAY = new HashMap<>();
    private static int ticks;

    private ParanormalEvents() {}

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register((ServerWorld world) -> {
            if (++ticks % 200 != 0) return;
            long day = world.getTimeOfDay() / 24000L;
            long time = world.getTimeOfDay() % 24000L;
            if (time < 13000L || time > 23000L) return;
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.isSpectator() || player.isCreative()) continue;
                Long previous = LAST_SIGNAL_DAY.get(player.getUuid());
                if (previous != null && previous == day) continue;
                // Редкая помеха — только сообщение и звук, без спавна мобов.
                if (world.random.nextInt(320) != 0) continue;
                player.sendMessage(Text.literal("§8[§2РАДИО N.O.R.A.§8] §7...неразборчивый сигнал..."), false);
                player.sendMessage(Text.literal("§8[§6ДИСПЕТЧЕР§8] §eЗафиксирован кратковременный всплеск неизвестной частоты. Проверьте оборудование."), false);
                LAST_SIGNAL_DAY.put(player.getUuid(), day);
            }
        });
    }
}
