package dev.nora.horror;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Первый прототип паранормальной активности N.O.R.A.
 * Редкая ночная встреча с существом «Силуэт».
 */
public final class ParanormalEvents {
    private static final Map<UUID, Long> LAST_ENCOUNTER_DAY = new HashMap<>();
    private static int tickCounter = 0;

    private ParanormalEvents() {}

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(serverWorld -> {
            tickCounter++;
            if (tickCounter % 100 != 0) return;

            long day = serverWorld.getTimeOfDay() / 24000L;
            long time = serverWorld.getTimeOfDay() % 24000L;
            if (time < 13000L || time > 23000L) return;

            for (ServerPlayerEntity player : serverWorld.getPlayers()) {
                if (player.isSpectator() || player.isCreative()) continue;
                Long previousDay = LAST_ENCOUNTER_DAY.get(player.getUuid());
                if (previousDay != null && previousDay == day) continue;

                // Небольшой шанс встречи во время ночного исследования.
                if (serverWorld.random.nextInt(240) != 0) continue;

                Vec3d look = player.getRotationVec(1.0F);
                double side = serverWorld.random.nextBoolean() ? 1.0 : -1.0;
                double x = player.getX() - look.x * 17.0 + look.z * 7.0 * side;
                double z = player.getZ() - look.z * 17.0 - look.x * 7.0 * side;
                BlockPos spawnPos = BlockPos.ofFloored(x, player.getY() + 2.0, z);

                VexEntity silhouette = new VexEntity(EntityType.VEX, serverWorld);
                silhouette.refreshPositionAndAngles(spawnPos, serverWorld.random.nextFloat() * 360.0F, 0.0F);
                silhouette.setCustomName(Text.literal("Силуэт"));
                silhouette.setCustomNameVisible(false);
                silhouette.setGlowing(true);
                silhouette.setTarget(player);
                silhouette.setPersistent();
                serverWorld.spawnEntity(silhouette);

                player.sendMessage(Text.literal("§8[§2РАДИО N.O.R.A.§8] §7...помехи..."), false);
                player.sendMessage(Text.literal("§8[§6ДИСПЕТЧЕР§8] §cИсследователь, мы зафиксировали движение рядом с вами. Вы это видите?"), false);
                LAST_ENCOUNTER_DAY.put(player.getUuid(), day);
            }
        });
    }
}
