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
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("gnezdo", "spider"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, SpiderModel::data);
        for (var type : Mobs.TYPES) EntityRendererRegistry.register(type, SpiderRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(Gnezdo.COCOON, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Gnezdo.PORTAL, RenderLayer.getTranslucent());
        SanityHud.init();
    }
}
