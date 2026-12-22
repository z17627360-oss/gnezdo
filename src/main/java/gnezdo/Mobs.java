package gnezdo;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class Mobs {
    public static final String[] IDS = {"tiny", "jumper", "venomous", "weaver", "hunter", "queen", "stalker", "tarantula", "brooder"};
    public static final List<EntityType<GnezdoSpider>> TYPES = new ArrayList<>();

    public static void register() {
        float[][] size = {{0.45f, 0.3f}, {0.8f, 0.5f}, {1.0f, 0.9f}, {1.0f, 0.8f}, {1.5f, 1.0f}, {3.0f, 3.8f}, {0.9f, 1.3f}, {1.6f, 1.0f}, {1.4f, 1.1f}};
        double[][] stats = { // здоровье, урон, скорость
                {4, 1, 0.3}, {12, 3, 0.33}, {16, 3, 0.3}, {20, 4, 0.28}, {45, 7, 0.33}, {600, 16, 0.32}, {14, 6, 0.34}, {42, 6, 0.26}, {24, 4, 0.28}};
        for (int i = 0; i < IDS.length; i++) {
            EntityType<GnezdoSpider> type = Registry.register(Registries.ENTITY_TYPE,
                    Identifier.of("gnezdo", IDS[i]),
                    EntityType.Builder.<GnezdoSpider>create(GnezdoSpider::new, SpawnGroup.MONSTER)
                            .dimensions(size[i][0], size[i][1]).maxTrackingRange(8).build(IDS[i]));
            TYPES.add(type);
            FabricDefaultAttributeRegistry.register(type, SpiderEntity.createSpiderAttributes()
                    .add(EntityAttributes.GENERIC_MAX_HEALTH, stats[i][0])
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, stats[i][1])
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, stats[i][2])
                    .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32)
                    .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, i == 5 ? 0.9 : i == 7 ? 0.4 : 0.0)
                    .add(EntityAttributes.GENERIC_STEP_HEIGHT, i == 5 ? 1.6 : 0.6));
        }
    }
}
