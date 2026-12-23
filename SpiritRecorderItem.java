package dev.nora.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Анализатор акустической обстановки: сообщает о реальных источниках движения поблизости. */
public class SpiritRecorderItem extends Item {
    public SpiritRecorderItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            var sources = world.getOtherEntities(user, new Box(user.getBlockPos()).expand(12.0),
                entity -> entity.isAlive() && (entity instanceof LivingEntity || entity.isVehicle()));
            long moving = sources.stream().filter(entity -> entity.getVelocity().horizontalLengthSquared() > 0.0025).count();
            user.sendMessage(Text.literal("§8[§2АУДИОРЕГИСТРАТОР§8] §7Анализ акустической обстановки завершён."), true);
            user.sendMessage(Text.literal("§7Источников активности в радиусе 12 блоков: §f" + sources.size()), false);
            user.sendMessage(Text.literal("§7Зафиксировано движущихся источников: §f" + moving), false);
            user.sendMessage(Text.literal(sources.isEmpty()
                ? "§aФоновая обстановка стабильна."
                : "§eРекомендуется повторить запись в тишине и сравнить показания."), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
