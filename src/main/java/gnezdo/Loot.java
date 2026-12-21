package gnezdo;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;

public class Loot {
    public static boolean needsKnife(LivingEntity e) {
        return e instanceof SpiderEntity || e instanceof CowEntity || e instanceof PigEntity
                || e instanceof ChickenEntity || e instanceof SheepEntity || e instanceof RabbitEntity;
    }

    private static void drop(LivingEntity e, ItemConvertible item, int min, int max) {
        int n = min + e.getRandom().nextInt(max - min + 1);
        for (int i = 0; i < n; i++) e.dropItem(item);
    }

    public static void butcher(LivingEntity e) {
        if (e instanceof SpiderEntity) {
            drop(e, Gnezdo.SKIN, 1, 2);
            drop(e, Gnezdo.SHELL, 0, 2);
            drop(e, Items.SPIDER_EYE, 0, 1);
            drop(e, Items.STRING, 0, 2);
            if (e instanceof CaveSpiderEntity) drop(e, Gnezdo.VENOM, 0, 1);
        } else if (e instanceof CowEntity) {
            drop(e, Items.BEEF, 1, 3); drop(e, Items.LEATHER, 0, 2);
        } else if (e instanceof PigEntity) {
            drop(e, Items.PORKCHOP, 1, 3);
        } else if (e instanceof ChickenEntity) {
            drop(e, Items.CHICKEN, 1, 1); drop(e, Items.FEATHER, 0, 2);
        } else if (e instanceof SheepEntity) {
            drop(e, Items.MUTTON, 1, 2); drop(e, Items.WHITE_WOOL, 1, 1);
        } else if (e instanceof RabbitEntity) {
            drop(e, Items.RABBIT, 0, 1); drop(e, Items.RABBIT_HIDE, 0, 1);
        }
    }
}
