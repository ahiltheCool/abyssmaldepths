package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import net.rpg_foundation.armor_api.client.ArmorRenderers;
import net.rpg_foundation.armor_api.client.GeoArmorRenderer;

public class ElderHelmetClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ArmorRenderers.register(
                GeoArmorRenderer.of(
                        Identifier.fromNamespaceAndPath(
                                "abyssmaldepths", "geo/elder_helm.geo.json"
                        ),
                        Identifier.fromNamespaceAndPath(
                                "abyssmaldepths", "textures/armor/elder_helm.png"
                        )
                ),
                ModItems.elder_helm
        );
    }
}