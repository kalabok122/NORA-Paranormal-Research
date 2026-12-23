package dev.nora.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ParanormalDetectorItem extends Item {
    public ParanormalDetectorItem(Settings settings) { super(settings); }
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            int reading = world.random.nextInt(5);
            String[] readings = {
                "Уровень фонового шума: низкий.",
                "Обнаружены нестабильные электромагнитные помехи.",
                "Кратковременный скачок показаний. Источник не установлен.",
                "Сигнал прерывается... Повторите измерение.",
                "Показания в норме. Поблизости ничего не обнаружено."
            };
            user.sendMessage(Text.literal("§8[§2ДЕТЕКТОР§8] §f" + readings[reading]), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
