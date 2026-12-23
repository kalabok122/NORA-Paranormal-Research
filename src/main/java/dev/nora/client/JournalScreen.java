package dev.nora.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class JournalScreen extends Screen {
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public JournalScreen() { super(Text.literal("Полевой журнал N.O.R.A.")); }

    @Override protected void init() {
        panelWidth = Math.min(440, this.width - 24);
        panelHeight = Math.min(270, this.height - 24);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        int listWidth = Math.min(142, panelWidth / 3);
        int buttonY = panelTop + panelHeight - 30;
        for (int i = 0; i < JournalState.TASKS.length; i++) {
            final int taskIndex = i;
            int y = panelTop + 48 + i * 42;
            addDrawableChild(ButtonWidget.builder(Text.literal((JournalState.getTrackedTask() == i ? "▶ " : "") + String.format("%02d  %s", i + 1, JournalState.TASKS[i].title())), button -> {
                JournalState.setTrackedTask(taskIndex);
                if (client != null) client.setScreen(new JournalScreen());
            }).dimensions(panelLeft + 12, y, listWidth - 18, 34).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
            .dimensions(panelLeft + panelWidth - 92, buttonY, 80, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xEE101914);
        context.fill(panelLeft + 2, panelTop + 2, panelLeft + panelWidth - 2, panelTop + 34, 0xFF26382B);
        context.drawText(textRenderer, "N.O.R.A.  /  ПОЛЕВОЙ ЖУРНАЛ", panelLeft + 12, panelTop + 13, 0xFFD5E8D2, false);
        context.drawText(textRenderer, "ЗАДАНИЯ ЭКСПЕДИЦИИ", panelLeft + 12, panelTop + 39, 0xFF8EAD91, false);

        int dividerX = panelLeft + Math.min(142, panelWidth / 3);
        context.fill(dividerX, panelTop + 38, dividerX + 1, panelTop + panelHeight - 38, 0xFF35483A);

        JournalState.Task task = JournalState.TASKS[JournalState.getTrackedTask()];
        int textX = dividerX + 14;
        int textY = panelTop + 54;
        context.drawText(textRenderer, "АКТИВНОЕ ЗАДАНИЕ", textX, textY, 0xFF9BC49B, false);
        context.drawText(textRenderer, task.title(), textX, textY + 19, 0xFFFFFFFF, false);
        drawWrapped(context, task.description(), textX, textY + 39, panelLeft + panelWidth - textX - 14, 0xFFCBD5CB);

        int progress = client != null && client.player != null ? JournalState.getProgress(client.player.getInventory(), task) : 0;
        int barX = textX;
        int barY = textY + 105;
        int barWidth = panelLeft + panelWidth - textX - 18;
        context.drawText(textRenderer, task.itemName(), barX, barY - 16, 0xFFD7E2D6, false);
        context.drawText(textRenderer, progress + "/" + task.requiredCount(), barX + barWidth - textRenderer.getWidth(progress + "/" + task.requiredCount()), barY - 16, 0xFFA8D69F, false);
        context.fill(barX, barY, barX + barWidth, barY + 8, 0xFF344237);
        int filled = (int)(barWidth * (progress / (float)task.requiredCount()));
        if (filled > 0) context.fill(barX, barY, barX + filled, barY + 8, 0xFF82B978);
        String status = progress >= task.requiredCount() ? "ЗАДАНИЕ ВЫПОЛНЕНО" : "ВЫПОЛНЕНИЕ";
        context.drawText(textRenderer, status, barX, barY + 17, progress >= task.requiredCount() ? 0xFF9DE18D : 0xFFB7C5B5, false);
        drawWrapped(context, "Подсказка: " + task.hint(), barX, barY + 37, barWidth, 0xFF89998A);
        context.drawText(textRenderer, "Выберите задание слева, чтобы изменить отслеживание.", panelLeft + 12, panelTop + panelHeight - 17, 0xFF788879, false);
        super.render(context, mouseX, mouseY, delta);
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
