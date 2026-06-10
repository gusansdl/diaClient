package org.mundo.diaclient.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.mundo.diaclient.network.DiaMenuClickPayloadSender;

public class DiaMainMenuScreen extends Screen {

    private static final Identifier BACKGROUND =
            Identifier.parse("diaclient:textures/gui/main_menu.png");

    private static final Identifier GGAMBU =
            Identifier.parse("diaclient:textures/gui/gganbu.png");

    private static final Identifier TITLE =
            Identifier.parse("diaclient:textures/gui/nickname.png");

    private static final Identifier DOGAM =
            Identifier.parse("diaclient:textures/gui/dogam.png");

    private static final Identifier ACHIEVEMENT =
            Identifier.parse("diaclient:textures/gui/achievements.png");

    private static final Identifier TRASH =
            Identifier.parse("diaclient:textures/gui/trash.png");

    private static final Identifier PRISON =
            Identifier.parse("diaclient:textures/gui/prison.png");

    private static final Identifier POST =
            Identifier.parse("diaclient:textures/gui/post.png");

    private static final int BG_W = 2048;
    private static final int BG_H = 1152;

    private static final float HOVER_SCALE = 1.10F;
    private static final int HIT_RADIUS = 145;

    private final float[] hover = new float[7];

    private final MenuItem[] items = new MenuItem[] {
            new MenuItem(7, GGAMBU,       330, 615, 612, 617, 220, 222),
            new MenuItem(4, TITLE,        590, 410, 558, 447, 235, 188),
            new MenuItem(5, DOGAM,       1020, 415, 612, 408, 285, 190),
            new MenuItem(6, ACHIEVEMENT, 1460, 405, 612, 408, 275, 183),
            new MenuItem(1, TRASH,        595, 790, 356, 408, 165, 189),
            new MenuItem(2, PRISON,      1024, 780, 580, 495, 260, 222),
            new MenuItem(3, POST,        1460, 790, 331, 408, 155, 191)
    };

    public DiaMainMenuScreen() {
        super(Component.literal(""));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        Layout layout = getLayout();

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                layout.x,
                layout.y,
                0.0F,
                0.0F,
                layout.w,
                layout.h,
                BG_W,
                BG_H,
                BG_W,
                BG_H
        );

        double ix = (mouseX - layout.x) / layout.scale;
        double iy = (mouseY - layout.y) / layout.scale;

        for (int i = 0; i < items.length; i++) {
            MenuItem item = items[i];
            updateHover(i, inCircle(ix, iy, item.iconX, item.iconY));
        }

        for (int i = 0; i < items.length; i++) {
            MenuItem item = items[i];
            drawIcon(graphics, layout, item, hover[i]);
        }

        drawBottomButtonScaleHover(graphics, layout, ix, iy);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Layout layout = getLayout();

        double ix = (event.x() - layout.x) / layout.scale;
        double iy = (event.y() - layout.y) / layout.scale;

        for (MenuItem item : items) {
            if (inCircle(ix, iy, item.iconX, item.iconY)) {
                DiaMenuClickPayloadSender.send(item.id);
                closeScreen();
                return true;
            }
        }

        if (inRect(ix, iy, 680, 1085, 925, 1150)) {
            DiaMenuClickPayloadSender.send(8);
            closeScreen();
            return true;
        }

        if (inRect(ix, iy, 955, 1085, 1165, 1150)) {
            DiaMenuClickPayloadSender.send(9);
            closeScreen();
            return true;
        }

        if (inRect(ix, iy, 1205, 1085, 1455, 1150)) {
            closeScreen();
            return true;
        }

        return true;
    }

    private void drawIcon(
            GuiGraphicsExtractor graphics,
            Layout layout,
            MenuItem item,
            float hoverValue
    ) {
        float scale = 1.0F + hoverValue * (HOVER_SCALE - 1.0F);

        int w = (int) (item.drawW * layout.scale * scale);
        int h = (int) (item.drawH * layout.scale * scale);
        int lift = (int) (hoverValue * 28 * layout.scale);

        int x = layout.x + (int) (item.iconX * layout.scale) - w / 2;
        int y = layout.y + (int) (item.iconY * layout.scale) - h / 2 - lift;

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                item.texture,
                x,
                y,
                0.0F,
                0.0F,
                w,
                h,
                item.texW,
                item.texH,
                item.texW,
                item.texH
        );
    }

    private void drawBottomButtonScaleHover(
            GuiGraphicsExtractor graphics,
            Layout layout,
            double ix,
            double iy
    ) {
        // 설정
        if (inRect(ix, iy, 680, 1085, 925, 1150)) {
            drawScaledButton(
                    graphics,
                    layout,

                    695,   // 왼쪽
                    1085,  // 위

                    768,   // 오른쪽
                    1135,  // 아래

                    1.08F
            );
        }

        // 순위
        if (inRect(ix, iy, 955, 1085, 1165, 1150)) {
            drawScaledButton(
                    graphics,
                    layout,

                    980,
                    1085,

                    1058,
                    1135,

                    1.08F
            );
        }

        // 나가기
        if (inRect(ix, iy, 1205, 1085, 1455, 1150)) {
            drawScaledButton(
                    graphics,
                    layout,

                    1250,
                    1085,

                    1370,
                    1135,

                    1.08F
            );
        }
    }

    private void drawScaledButton(
            GuiGraphicsExtractor graphics,
            Layout layout,
            int x1,
            int y1,
            int x2,
            int y2,
            float scale
    ) {
        int srcW = x2 - x1;
        int srcH = y2 - y1;

        int drawW = (int) (srcW * layout.scale * scale);
        int drawH = (int) (srcH * layout.scale * scale);

        int centerX = layout.x + (int) (((x1 + x2) / 2.0D) * layout.scale);
        int centerY = layout.y + (int) (((y1 + y2) / 2.0D) * layout.scale);

        int drawX = centerX - drawW / 2;
        int drawY = centerY - drawH / 2;

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                drawX,
                drawY,
                (float) x1,
                (float) y1,
                drawW,
                drawH,
                srcW,
                srcH,
                BG_W,
                BG_H
        );
    }

    private void updateHover(int index, boolean active) {
        float speed = 0.14F;

        if (active) {
            hover[index] = Math.min(1.0F, hover[index] + speed);
        } else {
            hover[index] = Math.max(0.0F, hover[index] - speed);
        }
    }

    private boolean inCircle(double mx, double my, double cx, double cy) {
        double dx = mx - cx;
        double dy = my - cy;
        return dx * dx + dy * dy <= HIT_RADIUS * HIT_RADIUS;
    }

    private boolean inRect(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx <= x2 && my >= y1 && my <= y2;
    }

    private void closeScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    private Layout getLayout() {
        double scale = Math.min(
                (double) this.width / BG_W,
                (double) this.height / BG_H
        );

        scale *= 0.70D;

        int drawW = (int) (BG_W * scale);
        int drawH = (int) (BG_H * scale);

        int drawX = (this.width - drawW) / 2;
        int drawY = (this.height - drawH) / 2;

        return new Layout(drawX, drawY, drawW, drawH, scale);
    }

    private record MenuItem(
            int id,
            Identifier texture,
            int iconX,
            int iconY,
            int texW,
            int texH,
            int drawW,
            int drawH
    ) {}

    private record Layout(
            int x,
            int y,
            int w,
            int h,
            double scale
    ) {}
}