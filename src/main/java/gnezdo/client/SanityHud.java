package gnezdo.client;

import gnezdo.SanityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

// Мозг слева от хотбара; стрелки внутри показывают, падает рассудок или растёт
public class SanityHud {
    private static final Identifier BRAIN = Identifier.of("gnezdo", "textures/gui/brain.png");
    private static final Identifier DOWN = Identifier.of("gnezdo", "textures/gui/arrow_down.png");
    private static final Identifier UP = Identifier.of("gnezdo", "textures/gui/arrow_up.png");
    private static float value = 100f;
    private static int trend = 0;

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
        long time = mc.world.getTime();
        int x = context.getScaledWindowWidth() / 2 - 91 - 50;
        int y = context.getScaledWindowHeight() - 24;
        if (value < 30f && time % 6 < 3) x += 1;

        float f = value / 100f;
        context.setShaderColor(1f, 0.35f + 0.65f * f, 0.4f + 0.6f * f, 1f);
        context.drawTexture(BRAIN, x, y, 20, 20, 0f, 0f, 16, 16, 16, 16);
        context.setShaderColor(1f, 1f, 1f, 1f);

        if (trend != 0) {
            float pulse = 0.65f + 0.35f * (float) Math.sin(time * 0.35);
            context.setShaderColor(1f, 1f, 1f, pulse);
            context.drawTexture(trend < 0 ? DOWN : UP, x + 7, y + 6, 0f, 0f, 6, 8, 6, 8);
            context.setShaderColor(1f, 1f, 1f, 1f);
        }
    }
}
