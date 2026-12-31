package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import java.util.Map;
import java.util.function.Function;

public class ModItems {
    public static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties setting) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("abyssmaldepths", name));
        T item = itemFactory.apply(setting.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static final ResourceKey<EquipmentAsset> SHARKBONE_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath("abyssmaldepths", "sharkbone")
    );

    public static final ArmorMaterial SHARKBONE_MATERIAL = new ArmorMaterial(
            33,
            Map.of(
                    ArmorType.BOOTS, 3,
                    ArmorType.LEGGINGS, 6,
                    ArmorType.CHESTPLATE, 8,
                    ArmorType.HELMET, 3,
                    ArmorType.BODY, 11
            ),
            10,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            2.0F,
            0.0F,
            ItemTags.REPAIRS_DIAMOND_ARMOR,
            SHARKBONE_ASSET
    );

    public static final Item RAW_FISH = register(
            "raw_fish",
            Item::new,
            new Item.Properties().food(
                    new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationModifier(0.3F)
                            .build(),
                    Consumables.defaultFood().build()
            )
    );

    public static final Item COOKED_FISH = register(
            "cooked_fish",
            Item::new,
            new Item.Properties().food(
                    new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.8F)
                            .build(),
                    Consumables.defaultFood().build()
            )
    );

    private static Item.Properties sharkboneProps(ArmorType type, double bubbles) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        ItemAttributeModifiers attrs = SHARKBONE_MATERIAL.createAttributes(type)
                .withModifierAdded(
                        Attributes.OXYGEN_BONUS,
                        new AttributeModifier(
                                Identifier.fromNamespaceAndPath("abyssmaldepths", "oxygen_" + type.getName()),
                                bubbles,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        slot
                );
        return new Item.Properties().humanoidArmor(SHARKBONE_MATERIAL, type).attributes(attrs).enchantable(15);
    }

    public static final ResourceKey<EquipmentAsset> ELDER_HELM_ASSET =
            ResourceKey.create(
                    EquipmentAssets.ROOT_ID,
                    Identifier.fromNamespaceAndPath("abyssmaldepths", "elder_guardian_helmet")
            );

    public static final ArmorMaterial ELDER_HELM_MATERIAL =
            new ArmorMaterial(
                    33,
                    Map.of(
                            ArmorType.HELMET, 3
                    ),
                    10,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    2.0F,
                    0.0F,
                    ItemTags.REPAIRS_DIAMOND_ARMOR,
                    ELDER_HELM_ASSET
            );

    public static final Item elder_helm = register(
            "elder_helm",
            ElderGuardianHelmetItem::new,
            new Item.Properties()
                    .humanoidArmor(ELDER_HELM_MATERIAL, ArmorType.HELMET)
                    .attributes(ELDER_HELM_MATERIAL.createAttributes(ArmorType.HELMET))
                    .enchantable(15)
    );

    public static final Item elder_spike = register("elder_spike", Item::new, new Item.Properties());
    public static final Item guardian_spike = register("guardian_spike", Item::new, new Item.Properties());
    public static final Item glow_crystal = register("glow_crystal", Item::new, new Item.Properties());
    public static final Item key = register("key", Item::new, new Item.Properties().durability(3));
    public static final Item shark_Bone = register("shark_bone", Item::new, new Item.Properties());
    public static final Item DIVINE_TRIDENT = register("divine_trident", DivineTridentItem::new, DivineTridentItem.properties());

    public static final Item SHARKBONE_HELMET = register("sharkbone_helmet", SharkboneArmorItem::new, sharkboneProps(ArmorType.HELMET, 2.0));
    public static final Item SHARKBONE_CHESTPLATE = register("sharkbone_chestplate", SharkboneArmorItem::new, sharkboneProps(ArmorType.CHESTPLATE, 3.0));
    public static final Item SHARKBONE_LEGGINGS = register("sharkbone_leggings", SharkboneArmorItem::new, sharkboneProps(ArmorType.LEGGINGS, 3.0));
    public static final Item SHARKBONE_BOOTS = register("sharkbone_boots", SharkboneArmorItem::new, sharkboneProps(ArmorType.BOOTS, 2.0));

    public static void initialize() {
    }
}
