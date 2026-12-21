package gnezdo.client;

import gnezdo.Mobs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class GnezdoClient implements ClientModInitializer {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("gnezdo", "spider"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, SpiderModel::data);
        for (var type : Mobs.TYPES) EntityRendererRegistry.register(type, SpiderRenderer::new);
    }
}
