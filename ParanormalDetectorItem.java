package dev.nora.item;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

/** Показывает реальные данные о ближайших уже существующих мобах. Ничего не создаёт. */
public class ParanormalDetectorItem extends Item {
    public ParanormalDetectorItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            List<MobEntity> nearby = world.getEntitiesByClass(MobEntity.class,
                new Box(user.getBlockPos()).expand(16.0), mob -> mob.isAlive() && mob != user);
            MobEntity nearest = nearby.stream().min(Comparator.comparingDouble(user::squaredDistanceTo)).orElse(null);
            if (nearest == null) {
                user.sendMessage(Text.literal("§8[§2ЭМП-ДЕТЕКТОР§8] §aВ радиусе 16 блоков движущиеся объекты не обнаружены."), true);
            } else {
                double distance = Math.sqrt(user.squaredDistanceTo(nearest));
                user.sendMessage(Text.literal("§8[§2ЭМП-ДЕТЕКТОР§8] §eОбнаружена движущаяся цель: §f" +
                    nearest.getDisplayName().getString() + " §7— " + String.format(java.util.Locale.ROOT, "%.1f", distance) + " м."), true);
            }
            user.sendMessage(Text.literal("§7Всего целей в радиусе: " + nearby.size()), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
