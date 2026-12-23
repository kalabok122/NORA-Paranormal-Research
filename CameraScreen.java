package dev.nora.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.client.util.ScreenshotRecorder;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CameraScreen extends Screen {
    public CameraScreen() { super(Text.literal("Полевой фотоаппарат")); }

    @Override
    protected void init() {
        int w = 250, h = 150;
        int x = (width - w) / 2, y = (height - h) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Сделать снимок PNG"), button -> {
            if (client != null && client.player != null) {
                try {
                    String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, "nora_" + stamp, client.getFramebuffer(), message -> client.execute(() -> {
                        if (client.player != null) client.player.sendMessage(Text.literal("§8[§2ФОТОАППАРАТ§8] §a" + message.getString()), false);
                    }));
                } catch (Exception exception) {
                    client.player.sendMessage(Text.literal("§c[N.O.R.A.] Не удалось сохранить снимок: " + exception.getMessage()), false);
                }
                close();
            }
        }).dimensions(x + 65, y + 105, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
            .dimensions(x + 190, y + 105, 50, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        int w=250, h=150, x=(width-w)/2, y=(height-h)/2;
        context.fill(x,y,x+w,y+h,0xEE101914);
        context.fill(x+2,y+2,x+w-2,y+27,0xFF26382B);
        context.drawText(textRenderer,"N.O.R.A. / ПОЛЕВОЙ ФОТОАППАРАТ",x+10,y+11,0xFFD7E8D2,false);
        context.fill(x+12,y+38,x+w-12,y+92,0xFF26312B);
        context.drawCenteredTextWithShadow(textRenderer,"ВИДОИСКАТЕЛЬ",width/2,y+59,0xFF9DB49C);
        context.drawCenteredTextWithShadow(textRenderer,"Снимок игрового кадра будет сохранён в папке screenshots.",width/2,y+82,0xFFCBD5CB);
        super.render(context,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause() { return false; }
}
