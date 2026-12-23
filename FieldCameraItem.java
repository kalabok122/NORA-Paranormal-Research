package dev.nora.item;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FieldCameraItem extends Item {
    public FieldCameraItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.sendMessage(Text.literal("§8[§2ФОТОАППАРАТ§8] §fКамера подготовлена. Используйте её для фиксации необычных явлений."), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
