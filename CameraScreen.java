package dev.nora.client;

import dev.nora.item.NoraItems;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CameraScreen extends Screen {
    public CameraScreen() { super(Text.literal("Полевой фотоаппарат N.O.R.A.")); }
    private int filmCount() {
        if (client == null || client.player == null) return 0;
        int count = 0;
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(NoraItems.CAMERA_FILM)) count += stack.getCount();
        }
        return count;
    }
    @Override protected void init() {
        int x = (width - 260) / 2, y = (height - 170) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Сделать снимок"), button -> takePhoto())
            .dimensions(x + 65, y + 112, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
            .dimensions(x + 205, y + 145, 48, 18).build());
    }
    private void takePhoto() {
        if (client == null || client.player == null) return;
        if (filmCount() < 1) {
            client.player.sendMessage(Text.literal("§c[N.O.R.A.] Нет фотоплёнки. Зарядите фотоаппарат."), false);
            return;
        }
        ClientPlayNetworking.send(dev.nora.NoraPackets.ACTION, PacketByteBufs.create().writeVarInt(1).writeVarInt(0));
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        ScreenshotRecorder.saveScreenshot(client.runDirectory, "nora_" + stamp, client.getFramebuffer(), message ->
            client.execute(() -> { if (client.player != null) client.player.sendMessage(Text.literal("§8[§2N.O.R.A.§8] §a" + message.getString()), false); }));
        close();
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        int w = 260, h = 170, x = (width-w)/2, y = (height-h)/2;
        context.fill(x,y,x+w,y+h,0xEE101914);
        context.fill(x+2,y+2,x+w-2,y+27,0xFF26382B);
        context.drawText(textRenderer,"N.O.R.A. / ПОЛЕВОЙ ФОТОАППАРАТ",x+10,y+11,0xFFD7E8D2,false);
        context.fill(x+12,y+38,x+w-12,y+99,0xFF26312B);
        context.drawCenteredTextWithShadow(textRenderer,"ВИДОИСКАТЕЛЬ",width/2,y+54,0xFF9DB49C);
        context.drawCenteredTextWithShadow(textRenderer,"ФОТОПЛЁНКА: " + filmCount(),width/2,y+75,filmCount()>0?0xFF9DE18D:0xFFFF7777);
        context.drawCenteredTextWithShadow(textRenderer,"Один снимок расходует один кадр плёнки.",width/2,y+91,0xFFCBD5CB);
        super.render(context,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause() { return false; }
}
