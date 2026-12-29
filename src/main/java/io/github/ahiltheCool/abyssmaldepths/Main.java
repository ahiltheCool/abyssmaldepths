package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;

public class Main implements ModInitializer {
    public static final String MOD_ID = "abyssmaldepths";

    public static final Holder<MobEffect> SHARKS_CURSE = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse"),
            new SharksCurseEffect()
    );

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(creativeTab -> {
                    creativeTab.accept(ModItems.elder_spike);
                    creativeTab.accept(ModItems.guardian_spike);
                    creativeTab.accept(ModItems.glow_crystal);
                    creativeTab.accept(ModItems.key);
                });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(creativeTab -> {
                    creativeTab.accept(ModItems.elder_helm);
                    creativeTab.accept(ModItems.SHARKBONE_HELMET);
                    creativeTab.accept(ModItems.SHARKBONE_CHESTPLATE);
                    creativeTab.accept(ModItems.SHARKBONE_LEGGINGS);
                    creativeTab.accept(ModItems.SHARKBONE_BOOTS);
                });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(creativeTab ->
                        creativeTab.accept(ModBlocks.glow_torch.asItem())
                );
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                boolean wearingSharkbone = false;
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    if (player.getItemBySlot(slot).getItem() instanceof SharkboneArmorItem) {
                        wearingSharkbone = true;
                        break;
                    }
                }
                if (!wearingSharkbone) {
                    AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
                    if (armor != null) {
                        armor.removeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "sharkbone_wet_armor"));
                    }
                }
            }
        });
    }
}
