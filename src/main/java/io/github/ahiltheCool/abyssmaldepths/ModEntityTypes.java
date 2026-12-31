package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntityTypes {

    private static final ResourceKey<EntityType<?>> SWORDFISH_KEY =
            ResourceKey.create(
                    Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(Main.MOD_ID, "swordfish")
            );
    private static final ResourceKey<EntityType<?>> SHARK_KEY =
            ResourceKey.create(
                    Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(Main.MOD_ID, "shark")
            );
    public static final EntityType<SwordfishEntity> SWORDFISH =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    SWORDFISH_KEY,
                    EntityType.Builder.of(
                                    SwordfishEntity::new,
                                    MobCategory.WATER_CREATURE
                            )
                            .sized(0.7F, 0.8F)
                            .build(SWORDFISH_KEY)
            );
    public static final EntityType<SharkEntity> SHARK =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    SHARK_KEY,
                    EntityType.Builder.of(
                                    SharkEntity::new,
                                    MobCategory.WATER_CREATURE
                            )
                            .sized(2.6F, 1.35F)
                            .build(SHARK_KEY)
            );
    private static final ResourceKey<EntityType<?>> ANGLERFISH_KEY =
            ResourceKey.create(
                    Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(Main.MOD_ID, "anglerfish")
            );
    public static final EntityType<AnglerfishEntity> ANGLERFISH =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    ANGLERFISH_KEY,
                    EntityType.Builder.of(
                                    AnglerfishEntity::new,
                                    MobCategory.WATER_CREATURE
                            )
                            .sized(1.0F, 1.0F)
                            .build(ANGLERFISH_KEY)
            );

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(
                SWORDFISH,
                SwordfishEntity.createAttributes().build()
        );
        FabricDefaultAttributeRegistry.register(
                SHARK,
                SharkEntity.createAttributes().build()
        );
        FabricDefaultAttributeRegistry.register(
                ANGLERFISH,
                AnglerfishEntity.createAttributes().build()
        );
    }
}
