package gnezdo;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;

public class Gear {
    public static final RegistryEntry<ArmorMaterial> CHITIN = Registry.registerReference(
            Registries.ARMOR_MATERIAL, Identifier.of("gnezdo", "chitin"),
            new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 7,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
                    12, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, () -> Ingredient.ofItems(Gnezdo.SHELL),
                    List.of(new ArmorMaterial.Layer(Identifier.of("gnezdo", "chitin"))), 1.0f, 0f));

    public static Item knife, fang, cleaver, venomBlade;

    private static Item add(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of("gnezdo", name), item);
    }

    private static Item sword(String name, ToolMaterial m, int damage, float speed) {
        return add(name, new SwordItem(m, new Item.Settings()
                .attributeModifiers(SwordItem.createAttributeModifiers(m, damage, speed))));
    }

    private static void armor(String name, ArmorItem.Type type) {
        add(name, new ArmorItem(CHITIN, type, new Item.Settings().maxDamage(type.getMaxDamage(20))));
    }

    public static void register() {
        knife = sword("skinning_knife", ToolMaterials.STONE, 1, -1.8f);
        fang = sword("fang_dagger", ToolMaterials.IRON, 2, -1.4f);
        cleaver = sword("chitin_cleaver", ToolMaterials.DIAMOND, 5, -3.0f);
        venomBlade = add("venom_blade", new SwordItem(ToolMaterials.IRON, new Item.Settings()
                .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 3, -2.4f))) {
            @Override
            public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
                return super.postHit(stack, target, attacker);
            }
        });
        armor("chitin_helmet", ArmorItem.Type.HELMET);
        armor("chitin_chestplate", ArmorItem.Type.CHESTPLATE);
        armor("chitin_leggings", ArmorItem.Type.LEGGINGS);
        armor("chitin_boots", ArmorItem.Type.BOOTS);
    }
}
