package dev.nora.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;

/** Приёмник фиксирует реальные условия среды и блоки, связанные с вибрациями. */
public class FrequencyReceiverItem extends Item {
    public FrequencyReceiverItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            BlockPos center = user.getBlockPos();
            int sculk = 0;
            for (BlockPos pos : BlockPos.iterate(center.add(-8,-4,-8), center.add(8,4,8))) {
                var block = world.getBlockState(pos).getBlock();
                if (block == Blocks.SCULK_SENSOR || block == Blocks.CALIBRATED_SCULK_SENSOR || block == Blocks.SCULK_SHRIEKER) sculk++;
            }
            String weather = world.isThundering() ? "грозовые атмосферные помехи" : world.isRaining() ? "осадки и широкополосный шум" : "низкий атмосферный шум";
            user.sendMessage(Text.literal("§8[§2ПРИЁМНИК ЧАСТОТ§8] §7Сканирование диапазона завершено."), true);
            user.sendMessage(Text.literal("§7Фон: §f" + weather + "§7."), false);
            user.sendMessage(Text.literal("§7Вибрационных блоков в зоне сканирования: §f" + sculk), false);
            user.sendMessage(Text.literal(sculk > 0 ? "§eОбнаружен источник структурированных вибраций." : "§aУстойчивый сигнал не обнаружен."), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
