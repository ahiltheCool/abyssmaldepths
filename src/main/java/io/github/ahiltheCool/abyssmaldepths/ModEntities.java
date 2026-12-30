package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
	private static final ResourceKey<EntityType<?>> POSEIDON_KEY = ResourceKey.create(
			Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("abyssmaldepths", "poseidon"));

	public static final EntityType<PoseidonEntity> POSEIDON = Registry.register(
			BuiltInRegistries.ENTITY_TYPE, POSEIDON_KEY,
			EntityType.Builder.<PoseidonEntity>of(PoseidonEntity::new, MobCategory.MONSTER)
					.sized(2.5F, 6.75F)
					.eyeHeight(5.5F)
					.fireImmune()
					.clientTrackingRange(10)
					.build(POSEIDON_KEY));

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(POSEIDON, PoseidonEntity.createAttributes());
	}
}
