package gnezdo;

import gnezdo.mixin.DropInvoker;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;

public class Loot {
    public static boolean butchering = false;

    public static boolean needsKnife(LivingEntity e) {
        return e instanceof MobEntity;
    }

    private static void drop(LivingEntity e, ItemConvertible item, int min, int max) {
        int n = min + e.getRandom().nextInt(max - min + 1);
        for (int i = 0; i < n; i++) e.dropItem(item);
    }

    public static void butcher(LivingEntity e, PlayerEntity player) {
        if (e instanceof GnezdoSpider spider) {
            int k = spider.kind();
            drop(e, Gnezdo.SKIN, 1, k == 4 || k == 7 || k == 5 ? 4 : 2);
            drop(e, Gnezdo.SHELL, k == 0 ? 0 : 1, k == 5 ? 12 : 2);
            drop(e, Items.SPIDER_EYE, 0, 1);
            drop(e, Items.STRING, 0, 2);
            if (k == 2 || k == 5 || k == 8) drop(e, Gnezdo.VENOM, k == 5 ? 3 : 0, k == 5 ? 5 : 1);
            if (k == 5) { drop(e, Gnezdo.HEART, 1, 1); drop(e, Items.DIAMOND, 3, 6); }
        } else {
            butchering = true;
            try {
                ((DropInvoker) e).gnezdo$dropLoot(e.getDamageSources().playerAttack(player), true);
            } finally {
                butchering = false;
            }
        }
    }
}
