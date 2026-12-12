package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.Random;

/**
 * Анимированное жуткое главное меню.
 * - Вместо надписи MINECRAFT: глючащее "GLITCH.exe".
 * - Глич лагает: застывает, мгновенно перескакивает по экрану, оставляет за собой образы и рвётся полосами.
 * - Плывут чёрные обломки, вспышки молний, помехи, глаза в темноте, шёпот и затемнения.
 */
public final class TitleFx {
    private static final Identifier FIGURE = GlitchMod.id("textures/gui/title_figure.png");
    private static final Identifier BG = Identifier.of("minecraft", "textures/gui/title/background/panorama_overlay.png");
    private static final int FIG_W = 390, FIG_H = 646;
    private static final String[] WHISPERS = {
            "i can see you", "it's me", "hi", "don't look away", "you left the door open", "found you", "wake up"
    };

    private TitleFx() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, tickDelta) -> render(ctx, s.width, s.height));
            }
        });
    }

    /** Закрывает ванильный логотип куском собственного фона и рисует "GLITCH.exe". */
    private static void drawLogo(DrawContext ctx, int w, int h, long t) {
        int rx = w / 2 - 155, ry = 20, rw = 310, rh = 92;
        float u = rx * 1280f / w, v = ry * 720f / h;
        ctx.drawTexture(BG, rx, ry, rw, rh, u, v, Math.max(1, Math.round(rw * 1280f / w)), Math.max(1, Math.round(rh * 720f / h)), 1280, 720);
        var tr = MinecraftClient.getInstance().textRenderer;
        Random lr = new Random(t / 90);
        String base = "GLITCH.exe";
        String noise = "█▒▓#@%&?";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < base.length(); i++) {
            sb.append(lr.nextInt(100) < 7 ? noise.charAt(lr.nextInt(noise.length())) : base.charAt(i));
        }
        String text = sb.toString();
        if (lr.nextInt(100) < 6) return; // иногда логотип мигает и пропадает
        float scale = 5f;
        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1f);
        int x = (int) (w / 2f / scale - tr.getWidth("GLITCH.exe") / 2f);
        int y = (int) (34 / scale);
        int jx = lr.nextInt(100) < 30 ? lr.nextInt(3) - 1 : 0;
        ctx.drawText(tr, text, x + jx - 1, y, 0xFF00FFFF, false);
        ctx.drawText(tr, text, x + jx + 1, y, 0xFFFF00FF, false);
        ctx.drawText(tr, text, x + jx, y, 0xFFFFFFFF, false);
        ctx.getMatrices().pop();
        if (lr.nextInt(100) < 25) { // полоса помех через логотип
            int by = ry + 8 + lr.nextInt(60);
            ctx.fill(rx - 20, by, rx + rw + 20, by + 2 + lr.nextInt(3), 0x90FF00FF);
        }
    }

    /** {x, y, масштаб} для окна времени idx: Глич появляется то слева, то справа, иногда вблизи. */
    private static float[] figPos(long idx, int w, int h) {
        Random z = new Random(idx * 7919L + 13);
        int zone = z.nextInt(100);
        float x, y, s = 1f;
        if (zone < 52) {
            x = -0.03f * w + z.nextInt(Math.max(1, (int) (0.2f * w)));
            y = 0.18f * h + z.nextInt(Math.max(1, (int) (0.12f * h)));
        } else if (zone < 82) {
            x = 0.68f * w + z.nextInt(Math.max(1, (int) (0.14f * w)));
            y = 0.2f * h + z.nextInt(Math.max(1, (int) (0.16f * h)));
        } else if (zone < 92) {
            s = 0.55f;
            x = z.nextInt(Math.max(1, (int) (0.85f * w)));
            y = 0.04f * h + z.nextInt(Math.max(1, (int) (0.1f * h)));
        } else {
            s = 1.35f;
            x = -0.12f * w;
            y = 0.02f * h;
        }
        return new float[]{x, y, s};
    }

    private static void sprite(DrawContext ctx, int x, int y, int fw, int fh) {
        ctx.drawTexture(FIGURE, x, y, fw, fh, 0f, 0f, FIG_W, FIG_H, FIG_W, FIG_H);
    }

    /** Глич лагает: стоит на старом месте, мгновенно перескакивает, оставляет образы, рвётся полосами. */
    private static void drawFigure(DrawContext ctx, int w, int h, long t) {
        long idx = t / 1500;
        float phase = (t % 1500) / 1500f;
        float[] cur = figPos(idx, w, h), prev = figPos(idx - 1, w, h);
        float x, y, s;
        if (phase < 0.2f) { // лаг: застыл на прошлом месте
            x = prev[0]; y = prev[1]; s = prev[2];
        } else {
            x = cur[0] + (float) Math.sin(t * 0.002) * 6f;
            y = cur[1] + (float) Math.cos(t * 0.0013) * 4f;
            s = cur[2];
        }
        Random jr = new Random(t / 70);
        if (jr.nextInt(100) < 25) {
            x += jr.nextInt(15) - 7;
            y += jr.nextInt(9) - 4;
        }
        int fh = (int) (h * 0.62f * s), fw = (int) (fh * (float) FIG_W / FIG_H);
        if (phase >= 0.2f && phase < 0.34f) { // образ на прошлом месте после прыжка
            int ph = (int) (h * 0.62f * prev[2]);
            sprite(ctx, (int) prev[0], (int) prev[1], (int) (ph * (float) FIG_W / FIG_H), ph);
        }
        sprite(ctx, (int) x, (int) y, fw, fh);
        // рваные полосы на самой фигуре
        Random tr = new Random(t / 90);
        if (tr.nextInt(100) < 65) {
            int n = 2 + tr.nextInt(5);
            for (int i = 0; i < n; i++) {
                int sy = tr.nextInt(FIG_H - 40), sh = 3 + tr.nextInt(26), shift = tr.nextInt(61) - 30;
                int dy = (int) y + Math.round(sy * fh / (float) FIG_H);
                ctx.drawTexture(FIGURE, (int) x + shift, dy, fw, Math.max(1, Math.round(sh * fh / (float) FIG_H)),
                        0f, (float) sy, FIG_W, sh, FIG_W, FIG_H);
            }
        }
    }

    private static void animate(DrawContext ctx, int w, int h, long t) {
        drawFigure(ctx, w, h, t);
        for (int i = 0; i < 36; i++) { // плывущие чёрные обломки сломанного мира
            float speed = 0.012f + (i % 5) * 0.006f;
            int x = (int) ((i * 977L + (long) (t * speed * 4)) % (w + 40)) - 20;
            int y = (int) ((i * 613L + (long) (t * speed * 3)) % (h + 40)) - 20;
            int s = 3 + (i * 7) % 9;
            ctx.fill(x, y, x + s, y + s, 0xFF050308);
            ctx.fill(x, y, x + s, y + 1, 0xFF6A2AA0);
        }
        long window = t / 7000;
        if (new Random(window * 31L).nextInt(100) < 70 && (t % 7000) < 140) ctx.fill(0, 0, w, h, 0x38FFFFFF); // молния
    }

    private static void render(DrawContext ctx, int w, int h) {
        long t = Util.getMeasuringTimeMs();
        long window = t / 4000;
        long inWindow = t % 4000;
        Random slot = new Random(t / 110);
        Random ev = new Random(window * 7919L);

        drawLogo(ctx, w, h, t);
        animate(ctx, w, h, t);
        ctx.fill(0, 0, w, h, 0x30000000);

        int glitchRoll = ev.nextInt(100);
        if (glitchRoll < 40 && inWindow < 550) { // помехи в начале некоторых окон
            int[] colors = {0xFFFFFF, 0x00FFFF, 0xFF00FF, 0xFF0000, 0x000000};
            int n = 8 + slot.nextInt(10);
            for (int i = 0; i < n; i++) {
                int y = slot.nextInt(h);
                int bh = 1 + slot.nextInt(Math.max(2, h / 22));
                int x = slot.nextInt(Math.max(1, w / 2));
                int bw = w / 4 + slot.nextInt(Math.max(1, w / 2));
                int alpha = 50 + slot.nextInt(110);
                ctx.fill(x, y, Math.min(w, x + bw), Math.min(h, y + bh), (alpha << 24) | colors[slot.nextInt(colors.length)]);
            }
        }

        int eyeRoll = ev.nextInt(100);
        int ex = w / 10 + ev.nextInt(Math.max(1, w * 4 / 5));
        int ey = h / 6 + ev.nextInt(Math.max(1, h * 2 / 3));
        if (eyeRoll < 35 && inWindow > 1000 && inWindow < 2700) {
            int fade = (int) Math.min(255, Math.min(inWindow - 1000, 2700 - inWindow) * 255 / 350);
            int a = Math.max(0, fade) << 24;
            ctx.fill(ex, ey, ex + 7, ey + 3, a | 0x00FFFF);
            ctx.fill(ex + 14, ey, ex + 21, ey + 3, a | 0xFF00FF);
        }

        int whisperRoll = ev.nextInt(100);
        String whisper = WHISPERS[ev.nextInt(WHISPERS.length)];
        int wx = 6 + ev.nextInt(Math.max(1, w / 2));
        int wy = h / 3 + ev.nextInt(Math.max(1, h / 2));
        if (whisperRoll < 25 && inWindow > 500 && inWindow < 2500) {
            ctx.drawText(MinecraftClient.getInstance().textRenderer, whisper, wx, wy, 0xFF3F5F5F, false);
        }

        if (ev.nextInt(100) < 8 && inWindow > 3300 && inWindow < 3380) ctx.fill(0, 0, w, h, 0xFF000000);
    }
}
