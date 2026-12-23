package dev.nora.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FieldRadioItem extends Item {
    public FieldRadioItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {
            user.sendMessage(Text.literal("§8[§2N.O.R.A. RADIO§8] §7Searching for an available channel..."), false);
            user.sendMessage(Text.literal("§8[§2N.O.R.A. RADIO§8] §fConnection established."), false);
            user.sendMessage(Text.literal("§8[§2DISPATCH§8] §fResearcher, report to the field terminal. Your first assignment is pending."), false);
        }

        return TypedActionResult.success(stack, world.isClient);
    }
}
