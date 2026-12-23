package dev.nora.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class SpiritRecorderItem extends Item {
    public SpiritRecorderItem(Settings settings) { super(settings); }
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.sendMessage(Text.literal("§8[§2АУДИОРЕГИСТРАТОР§8] §7Запись начата. §fСлушайте внимательно: на записи могут появиться звуки, которых вы не слышали."), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
