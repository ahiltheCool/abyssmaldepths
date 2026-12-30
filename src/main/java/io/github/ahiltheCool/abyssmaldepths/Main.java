
package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public class Main implements ModInitializer {

    public static final String MOD_ID = "abyssmaldepths";

    public static final Holder<MobEffect> SHARKS_CURSE =
            Registry.registerForHolder(
                    BuiltInRegistries.MOB_EFFECT,
                    Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse"),
                    new SharksCurseEffect()
            );

    @Override
    public void onInitialize() {


        ModItems.initialize();
        ModBlocks.initialize();
        ModEntityTypes.initialize();
        ModEntities.initialize();

        ModPortal.initialize();
        PortalFrame.initialize();

        SpawnPlacements.register(
                ModEntityTypes.SWORDFISH,
                SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, world, reason, pos, random) ->
                        pos.getY() >= 110
                                && pos.getY() <= 189
                                && world.getFluidState(pos).is(FluidTags.WATER)
                                && world.getFluidState(pos.above()).is(FluidTags.WATER)
                                && world.getFluidState(pos.below()).is(FluidTags.WATER)
        );

        ResourceKey<LootTable> guardianLootTable = ResourceKey.create(
                Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath("minecraft", "entities/guardian")
        );

        ResourceKey<LootTable> elderGuardianLootTable =
                ResourceKey.create(
                        Registries.LOOT_TABLE,
                        Identifier.fromNamespaceAndPath("minecraft", "entities/elder_guardian")
                );

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {

            // Guardian drops
            if (source.isBuiltin() && guardianLootTable.equals(key)) {
                LootPool.Builder pool = LootPool.lootPool()
                        .add(LootItem.lootTableItem(ModItems.guardian_spike))
                        .when(LootItemRandomChanceCondition.randomChance(1F));

                tableBuilder.withPool(pool);
            }

            // Elder Guardian drops
            if (source.isBuiltin() && elderGuardianLootTable.equals(key)) {
                LootPool.Builder pool = LootPool.lootPool()
                        .add(LootItem.lootTableItem(ModItems.elder_spike))
                        .when(LootItemRandomChanceCondition.randomChance(0.33F));

                tableBuilder.withPool(pool);
            }
        });

        // Ingredients creative tab
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(creativeTab -> {
                    creativeTab.accept(ModItems.elder_spike);
                    creativeTab.accept(ModItems.guardian_spike);
                    creativeTab.accept(ModItems.glow_crystal);
                    creativeTab.accept(ModItems.key);
                    creativeTab.accept(ModItems.shark_Bone);
                    creativeTab.accept(ModItems.RAW_FISH);
                    creativeTab.accept(ModItems.COOKED_FISH);
                });

        // Combat creative tab
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(creativeTab -> {
                    creativeTab.accept(ModItems.elder_helm);
                    creativeTab.accept(ModItems.SHARKBONE_HELMET);
                    creativeTab.accept(ModItems.SHARKBONE_CHESTPLATE);
                    creativeTab.accept(ModItems.SHARKBONE_LEGGINGS);
                    creativeTab.accept(ModItems.SHARKBONE_BOOTS);
                });

        // Functional blocks creative tab
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(creativeTab ->
                        creativeTab.accept(ModBlocks.glow_torch.asItem())
                );

        // Sharkbone armor handling
        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {

                boolean wearingSharkbone = false;

                for (EquipmentSlot slot : new EquipmentSlot[]{
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                }) {

                    if (player.getItemBySlot(slot).getItem()
                            instanceof SharkboneArmorItem) {
                        wearingSharkbone = true;
                        break;
                    }
                }

                if (!wearingSharkbone) {
                    AttributeInstance armor =
                            player.getAttribute(Attributes.ARMOR);

                    if (armor != null) {
                        armor.removeModifier(
                                Identifier.fromNamespaceAndPath(
                                        MOD_ID,
                                        "sharkbone_wet_armor"
                                )
                        );
                    }
                }
            }
        });
    }
}
