package dev.nora.client;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public final class JournalState {
    public record Task(String title, String description, String itemName, Item requiredItem, int requiredCount, String hint) {}

    public static final Task[] TASKS = new Task[] {
        new Task("Подготовка лагеря", "Соберите запас древесины для оборудования временного лагеря.", "Еловые брёвна", Items.SPRUCE_LOG, 8, "Еловые деревья часто встречаются в тайге."),
        new Task("Запас строительных материалов", "Подготовьте камень для укрепления временного убежища.", "Булыжник", Items.COBBLESTONE, 24, "Камень можно добыть практически под землёй."),
        new Task("Аварийное освещение", "Подготовьте факелы для освещения периметра лагеря.", "Факелы", Items.TORCH, 16, "Для факелов понадобятся уголь и палки.")
    };

    private static int trackedTask = 0;
    private JournalState() {}

    public static int getTrackedTask() { return trackedTask; }
    public static void setTrackedTask(int index) {
        if (index >= 0 && index < TASKS.length) trackedTask = index;
    }
    public static int getProgress(PlayerInventory inventory, Task task) {
        int count = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            var stack = inventory.getStack(slot);
            if (stack.isOf(task.requiredItem())) count += stack.getCount();
        }
        return Math.min(count, task.requiredCount());
    }
    public static boolean isComplete(PlayerInventory inventory, Task task) {
        return getProgress(inventory, task) >= task.requiredCount();
    }
}
