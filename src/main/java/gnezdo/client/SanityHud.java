package gnezdo.client;

import com.mojang.blaze3d.systems.RenderSystem;
import gnezdo.Gnezdo;
import gnezdo.SanityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Мозг слева от хотбара уменьшается вместе с рассудком; при низком рассудке по экрану ползут пауки
public class SanityHud {
    private static final Identifier BRAIN = Identifier.of("gnezdo", "textures/gui/brain.png");
    private static final Identifier DOWN = Identifier.of("gnezdo", "textures/gui/arrow_down.png");
    private static final Identifier UP = Identifier.of("gnezdo", "textures/gui/arrow_up.png");
    private static final Identifier[] CRAWLER = {
            Identifier.of("gnezdo", "textures/gui/crawler_a.png"), Identifier.of("gnezdo", "textures/gui/crawler_b.png")};
    private static final Random RANDOM = new Random();

    private static float value = 100f;
    private static int trend = 0;
    private static float clock = 0f;
    private static float lastSound = -1000f;
    private static final List<float[]> CRAWLERS = new ArrayList<>(); // x, y, dx, dy, возраст

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(SanityPayload.ID, (payload, context) -> {
            value = payload.value();
            trend = payload.trend();
        });
        HudRenderCallback.EVENT.register(SanityHud::render);
    }

    private static void render(DrawContext context, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (mc.player.isCreative() || mc.player.isSpectator()) return;
        float dt = Math.min(counter.getLastFrameDuration(), 4f);
        clock += dt;
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        RenderSystem.enableBlend();

        // экран темнеет, когда рассудок почти кончился
        if (value < 20f) {
            int alpha = (int) (130 * (1f - value / 20f));
            context.fill(0, 0, w, h, alpha << 24);
        }

        // пауки ползут по экрану
        if (value < 40f) {
            int max = 1 + (int) ((40f - value) / 9f);
            if (CRAWLERS.size() < max && RANDOM.nextFloat() < 0.02f * dt) spawnCrawler(w, h);
        }
        for (int i = CRAWLERS.size() - 1; i >= 0; i--) {
            float[] c = CRAWLERS.get(i);
            c[0] += c[2] * dt;
            c[1] += c[3] * dt;
            c[4] += dt;
            if (c[0] < -80 || c[0] > w + 80 || c[1] < -80 || c[1] > h + 80) {
                CRAWLERS.remove(i);
                continue;
            }
            float size = 48f + 20f * (1f - value / 40f);
            float angle = (float) Math.toDegrees(Math.atan2(c[3], c[2])) + 90f;
            int frame = ((int) (clock / 3f)) % 2;
            var m = context.getMatrices();
            m.push();
            m.translate(c[0], c[1], 0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
            context.drawTexture(CRAWLER[frame], (int) (-size / 2), (int) (-size / 2), (int) size, (int) size,
                    0f, 0f, 96, 96, 96, 96);
            m.pop();
        }
        if (!CRAWLERS.isEmpty() && clock - lastSound > 70f) {
            lastSound = clock;
            mc.getSoundManager().play(PositionedSoundInstance.master(Gnezdo.CRAWL, 1.0f, 0.9f));
        }

        // мозг: чем меньше рассудка, тем меньше мозг
        float f = Math.max(0f, Math.min(1f, value / 100f));
        float scale = 0.4f + 0.6f * f;
        int bw = (int) (36 * scale), bh = (int) (30 * scale);
        int cx = w / 2 - 91 - 34, by = h - 8;
        int x = cx - bw / 2 + (value < 30f && clock % 6 < 3 ? 1 : 0);
        int y = by - bh;
        context.setShaderColor(1f, 0.55f + 0.45f * f, 0.55f + 0.45f * f, 1f);
        context.drawTexture(BRAIN, x, y, bw, bh, 0f, 0f, 90, 75, 90, 75);
        context.setShaderColor(1f, 1f, 1f, 1f);

        if (trend != 0) {
            float pulse = 0.65f + 0.35f * (float) Math.sin(clock * 0.35);
            context.setShaderColor(1f, 1f, 1f, pulse);
            context.drawTexture(trend < 0 ? DOWN : UP, cx - 3, y + bh / 2 - 4, 0f, 0f, 6, 8, 6, 8);
            context.setShaderColor(1f, 1f, 1f, 1f);
        }
    }

    private static void spawnCrawler(int w, int h) {
        float x, y;
        switch (RANDOM.nextInt(4)) {
            case 0 -> { x = -60; y = RANDOM.nextFloat() * h; }
            case 1 -> { x = w + 60; y = RANDOM.nextFloat() * h; }
            case 2 -> { x = RANDOM.nextFloat() * w; y = -60; }
            default -> { x = RANDOM.nextFloat() * w; y = h + 60; }
        }
        float tx = w * (0.25f + RANDOM.nextFloat() * 0.5f), ty = h * (0.25f + RANDOM.nextFloat() * 0.5f);
        float dx = tx - x, dy = ty - y;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float speed = 1.6f + RANDOM.nextFloat() * 1.4f;
        CRAWLERS.add(new float[]{x, y, dx / len * speed, dy / len * speed, 0f});
    }
}
