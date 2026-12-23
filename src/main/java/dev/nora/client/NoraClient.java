package dev.nora.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import dev.nora.item.NoraItems;
import net.minecraft.util.TypedActionResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class NoraClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        HudRenderCallback.EVENT.register((DrawContext context, float tickDelta) -> renderTrackedTask(context));
        UseItemCallback.EVENT.register((player, world, hand) -> {
            var stack = player.getStackInHand(hand);
            if (world.isClient && stack.isOf(NoraItems.FIELD_JOURNAL)) {
                MinecraftClient.getInstance().setScreen(new JournalScreen());
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });
    }

    private void renderTrackedTask(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.currentScreen != null) return;
        JournalState.Task task = JournalState.TASKS[JournalState.getTrackedTask()];
        int progress = JournalState.getProgress(client.player.getInventory(), task);
        int width = 154;
        int x = context.getScaledWindowWidth() - width - 8;
        int y = 10;
        context.fill(x, y, x + width, y + 48, 0xB8101914);
        context.fill(x, y, x + 2, y + 48, 0xFF83B77A);
        context.drawText(client.textRenderer, "N.O.R.A.  /  ЗАДАНИЕ", x + 8, y + 6, 0xFF9BC49B, false);
        String title = task.title();
        if (client.textRenderer.getWidth(title) > width - 16) title = client.textRenderer.trimToWidth(title, width - 16);
        context.drawText(client.textRenderer, title, x + 8, y + 19, 0xFFFFFFFF, false);
        String amount = progress + "/" + task.requiredCount() + "  " + task.itemName();
        context.drawText(client.textRenderer, amount, x + 8, y + 33, 0xFFB7CDB4, false);
    }
}
