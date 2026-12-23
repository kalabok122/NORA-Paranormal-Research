package dev.nora.item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FieldJournalItem extends Item {
    private static final int REQUIRED = 8;
    private static final String DONE = "NoraSupplyTaskCompleted";
    public FieldJournalItem(Settings settings) { super(settings); }
    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack journal = user.getStackInHand(hand);
        if (!world.isClient) {
            if (journal.getOrCreateNbt().getBoolean(DONE)) {
                user.sendMessage(Text.literal("§2[ПОЛЕВОЙ ЖУРНАЛ] §aЗадание выполнено. Ожидайте новых указаний диспетчера."), false);
            } else {
                int count = 0;
                for (ItemStack stack : user.getInventory().main) if (stack.isOf(Items.SPRUCE_LOG)) count += stack.getCount();
                user.sendMessage(Text.literal("§8§m--------------------------------"), false);
                user.sendMessage(Text.literal("§2N.O.R.A. §7/ ПОЛЕВОЙ ЖУРНАЛ"), false);
                user.sendMessage(Text.literal("§fЗАДАНИЕ 01: Подготовка лагеря"), false);
                user.sendMessage(Text.literal("§7Диспетчер: §f«Подготовьте запас древесины для временного лагеря»"), false);
                user.sendMessage(Text.literal("§fЕловые брёвна: §e" + count + "§7 / §e" + REQUIRED), false);
                if (count >= REQUIRED) {
                    journal.getOrCreateNbt().putBoolean(DONE, true);
                    user.sendMessage(Text.literal("§aЗАДАНИЕ ВЫПОЛНЕНО. §fЗапас древесины принят."), false);
                } else user.sendMessage(Text.literal("§7Подсказка: еловые деревья часто встречаются в тайге."), false);
                user.sendMessage(Text.literal("§8§m--------------------------------"), false);
            }
        }
        return TypedActionResult.success(journal, world.isClient);
    }
}
