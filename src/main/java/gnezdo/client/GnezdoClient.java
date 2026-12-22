package gnezdo.client;

import gnezdo.Gnezdo;
import gnezdo.Mobs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class GnezdoClient implements ClientModInitializer {
    public static final EntityModelLayer[] LAYERS = new EntityModelLayer[9];

    @Override
    public void onInitializeClient() {
        for (int i = 0; i < 9; i++) {
            final int kind = i;
            LAYERS[i] = new EntityModelLayer(Identifier.of("gnezdo", "spider_" + i), "main");
            EntityModelLayerRegistry.registerModelLayer(LAYERS[i], () -> SpiderModel.data(kind));
            EntityRendererRegistry.register(Mobs.TYPES.get(i), ctx -> new SpiderRenderer(ctx, kind));
        }
        BlockRenderLayerMap.INSTANCE.putBlock(Gnezdo.COCOON, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Gnezdo.PORTAL, RenderLayer.getTranslucent());
        SanityHud.init();
    }
}
