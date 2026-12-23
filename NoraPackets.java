package dev.nora;

import dev.nora.item.NoraItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public final class NoraPackets {
    public static final Identifier ACTION = new Identifier(NoraMod.MOD_ID, "action");
    private NoraPackets() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(ACTION, (server, player, handler, buf, responseSender) -> {
            int action = buf.readVarInt();
            int task = buf.readVarInt();
            server.execute(() -> {
                if (action == 1) {
                    if (removeItems(player, NoraItems.CAMERA_FILM, 1)) {
                        player.sendMessage(net.minecraft.text.Text.literal("§8[N.O.R.A.] §aКадр проявлен. Плёнка израсходована."), true);
                    } else player.sendMessage(net.minecraft.text.Text.literal("§cВ фотоаппарате закончилась фотоплёнка."), true);
                } else if (action == 0) {
                    Item required = task == 0 ? Items.SPRUCE_LOG : task == 1 ? Items.COBBLESTONE : Items.TORCH;
                    int amount = task == 0 ? 8 : task == 1 ? 24 : 16;
                    if (task < 0 || task > 2 || !removeItems(player, required, amount)) {
                        player.sendMessage(net.minecraft.text.Text.literal("§c[N.O.R.A.] Недостаточно предметов для сдачи задания."), false);
                        return;
                    }
                    Item reward = task == 0 ? NoraItems.CAMERA_FILM : task == 1 ? Items.IRON_INGOT : Items.GOLD_INGOT;
                    int rewardCount = task == 0 ? 4 : task == 1 ? 3 : 2;
                    if (!player.giveItemStack(new ItemStack(reward, rewardCount))) player.dropItem(new ItemStack(reward, rewardCount), false);
                    player.sendMessage(net.minecraft.text.Text.literal("§8[§2N.O.R.A.§8] §aЗадание сдано. Награда: " + rewardCount + " × " + reward.getName().getString()), false);
                }
            });
        });
    }

    private static boolean removeItems(net.minecraft.server.network.ServerPlayerEntity player, Item item, int amount) {
        int found = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(item)) found += stack.getCount();
        }
        if (found < amount) return false;
        int left = amount;
        for (int i = 0; i < player.getInventory().size() && left > 0; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(item)) {
                int take = Math.min(left, stack.getCount());
                stack.decrement(take);
                left -= take;
            }
        }
        return true;
    }
}
