package dev.nora.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import dev.nora.NoraPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketByteBufs;

public class JournalScreen extends Screen {
    private int panelLeft, panelTop, panelWidth, panelHeight;

    public JournalScreen() { super(Text.literal("Полевой журнал N.O.R.A.")); }

    @Override protected void init() {
        panelWidth = Math.min(460, this.width - 20);
        panelHeight = Math.min(292, this.height - 20);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        int listWidth = Math.min(158, panelWidth / 3);
        for (int i = 0; i < JournalState.TASKS.length; i++) {
            final int taskIndex = i;
            int y = panelTop + 49 + i * 43;
            String prefix = JournalState.isCompleted(i) ? "✓ " : (JournalState.getTrackedTask() == i ? "▶ " : "");
            String label = prefix + String.format("%02d  %s", i + 1, JournalState.TASKS[i].title());
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
                if (!JournalState.isCompleted(taskIndex)) {
                    JournalState.setTrackedTask(taskIndex);
                    if (client != null) client.setScreen(new JournalScreen());
                }
            }).dimensions(panelLeft + 10, y, listWidth - 16, 34).build());
        }

        int buttonY = panelTop + panelHeight - 34;
        if (client != null && client.player != null && !JournalState.allCompleted()) {
            JournalState.Task task = JournalState.TASKS[JournalState.getTrackedTask()];
            boolean ready = JournalState.isReadyToClose(client.player.getInventory(), task);
            addDrawableChild(ButtonWidget.builder(Text.literal(ready ? "Сдать задание" : "Ещё не выполнено"), button -> {
                if (ready && client != null) {
                    int completedTask = JournalState.getTrackedTask();
                    ClientPlayNetworking.send(NoraPackets.ACTION, PacketByteBufs.create().writeVarInt(0).writeVarInt(completedTask));
                    if (JournalState.closeTrackedTask()) client.setScreen(new JournalScreen());
                }
            }).dimensions(panelLeft + panelWidth - 190, buttonY, 126, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Выход"), button -> close())
            .dimensions(panelLeft + panelWidth - 56, buttonY, 46, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xEE101914);
        context.fill(panelLeft + 2, panelTop + 2, panelLeft + panelWidth - 2, panelTop + 35, 0xFF26382B);
        context.drawText(textRenderer, "N.O.R.A.  /  ПОЛЕВОЙ ЖУРНАЛ", panelLeft + 12, panelTop + 13, 0xFFD5E8D2, false);
        context.drawText(textRenderer, "ЗАДАНИЯ ЭКСПЕДИЦИИ", panelLeft + 12, panelTop + 40, 0xFF8EAD91, false);

        int dividerX = panelLeft + Math.min(158, panelWidth / 3);
        context.fill(dividerX, panelTop + 38, dividerX + 1, panelTop + panelHeight - 42, 0xFF35483A);

        if (JournalState.allCompleted()) {
            context.drawText(textRenderer, "ВСЕ ПОРУЧЕНИЯ ВЫПОЛНЕНЫ", dividerX + 14, panelTop + 66, 0xFF9DE18D, false);
            drawWrapped(context, "Диспетчер пока не назначил новых задач. Оставайтесь на связи и продолжайте исследование территории.", dividerX + 14, panelTop + 88, panelLeft + panelWidth - dividerX - 28, 0xFFCBD5CB);
        } else {
            JournalState.Task task = JournalState.TASKS[JournalState.getTrackedTask()];
            int textX = dividerX + 14;
            int textY = panelTop + 55;
            context.drawText(textRenderer, "ОТСЛЕЖИВАЕМОЕ ЗАДАНИЕ", textX, textY, 0xFF9BC49B, false);
            context.drawText(textRenderer, task.title(), textX, textY + 19, 0xFFFFFFFF, false);
            drawWrapped(context, task.description(), textX, textY + 39, panelLeft + panelWidth - textX - 14, 0xFFCBD5CB);

            int progress = client != null && client.player != null ? JournalState.getProgress(client.player.getInventory(), task) : 0;
            int barX = textX, barY = textY + 112;
            int barWidth = panelLeft + panelWidth - textX - 18;
            context.drawText(textRenderer, task.itemName(), barX, barY - 16, 0xFFD7E2D6, false);
            String amount = progress + "/" + task.requiredCount();
            context.drawText(textRenderer, amount, barX + barWidth - textRenderer.getWidth(amount), barY - 16, 0xFFA8D69F, false);
            context.fill(barX, barY, barX + barWidth, barY + 8, 0xFF344237);
            int filled = (int)(barWidth * (progress / (float)task.requiredCount()));
            if (filled > 0) context.fill(barX, barY, barX + filled, barY + 8, 0xFF82B978);
            boolean ready = progress >= task.requiredCount();
            context.drawText(textRenderer, ready ? "ГОТОВО К ЗАКРЫТИЮ" : "ВЫПОЛНЕНИЕ", barX, barY + 17, ready ? 0xFF9DE18D : 0xFFB7C5B5, false);
            drawWrapped(context, "Подсказка: " + task.hint(), barX, barY + 37, barWidth, 0xFF89998A);
            String reward = "Награда: " + (JournalState.getTrackedTask() == 0 ? "4 фотоплёнки" : JournalState.getTrackedTask() == 1 ? "3 железных слитка" : "2 золотых слитка");
            context.drawText(textRenderer, reward, barX, barY + 62, 0xFFE3C77A, false);
            context.drawText(textRenderer, "Выполнено: " + completedCount() + "/" + JournalState.TASKS.length, textX, panelTop + panelHeight - 51, 0xFF9BAA9A, false);
        }
        context.drawText(textRenderer, "Выберите поручение слева. Выполненное можно закрыть кнопкой ниже.", panelLeft + 12, panelTop + panelHeight - 17, 0xFF788879, false);
        super.render(context, mouseX, mouseY, delta);
    }

    private int completedCount() {
        int count = 0;
        for (int i = 0; i < JournalState.TASKS.length; i++) if (JournalState.isCompleted(i)) count++;
        return count;
    }

    private void drawWrapped(DrawContext context, String text, int x, int y, int maxWidth, int color) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (textRenderer.getWidth(candidate) > maxWidth && line.length() > 0) {
                context.drawText(textRenderer, line.toString(), x, lineY, color, false);
                lineY += 12;
                line = new StringBuilder(word);
            } else line = new StringBuilder(candidate);
        }
        if (line.length() > 0) context.drawText(textRenderer, line.toString(), x, lineY, color, false);
    }

    @Override public boolean shouldPause() { return false; }
}
