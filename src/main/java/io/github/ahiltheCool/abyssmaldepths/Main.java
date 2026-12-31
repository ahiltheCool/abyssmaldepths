package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.phys.Vec3;

public class Main implements ModInitializer {

    public static final String MOD_ID = "abyssmaldepths";

    public static final ResourceKey<Level> ABYSS_OCEAN_KEY = ResourceKey.create(
            Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(MOD_ID, "abyss_ocean")
    );

    private static final Identifier WET_ARMOR_ID = Identifier.fromNamespaceAndPath(MOD_ID, "sharkbone_wet_armor");
    private static final Identifier CURSE_SPEED_ID = Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse_speed");
    private static final Identifier CURSE_DAMAGE_ID = Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse_damage");
    private static final Identifier CURSE_WATER_SPEED_ID = Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse_water_speed");

    private static int nextLightningTicks = 100;

    public static final Holder<MobEffect> SHARKS_CURSE =
            Registry.registerForHolder(
                    BuiltInRegistries.MOB_EFFECT,
                    Identifier.fromNamespaceAndPath(MOD_ID, "sharks_curse"),
                    new SharksCurseEffect()
            );

    public static final Feature<NoneFeatureConfiguration> POSEIDON_COLOSSEUM_FEATURE =
            Registry.register(
                    BuiltInRegistries.FEATURE,
                    Identifier.fromNamespaceAndPath(MOD_ID, "poseidon_colosseum"),
                    new PoseidonColosseumFeature(NoneFeatureConfiguration.CODEC)
            );

    public static final StructurePieceType POSEIDON_COLOSSEUM_PIECE_TYPE =
            Registry.register(
                    BuiltInRegistries.STRUCTURE_PIECE,
                    Identifier.fromNamespaceAndPath(MOD_ID, "poseidon_colosseum_piece"),
                    (StructurePieceType) PoseidonColosseumStructure.Piece::new
            );

    public static final StructureType<PoseidonColosseumStructure> POSEIDON_COLOSSEUM_STRUCTURE_TYPE =
            Registry.register(
                    BuiltInRegistries.STRUCTURE_TYPE,
                    Identifier.fromNamespaceAndPath(MOD_ID, "poseidon_colosseum"),
                    () -> PoseidonColosseumStructure.CODEC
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

        SpawnPlacements.register(
                ModEntityTypes.SHARK,
                SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, world, reason, pos, random) ->
                        pos.getY() >= 90
                                && pos.getY() <= 185
                                && world.getFluidState(pos).is(FluidTags.WATER)
                                && world.getFluidState(pos.above()).is(FluidTags.WATER)
                                && world.getFluidState(pos.below()).is(FluidTags.WATER)
        );

        SpawnPlacements.register(
                ModEntityTypes.ANGLERFISH,
                SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, world, reason, pos, random) ->
                        pos.getY() <= 30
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

            if (source.isBuiltin() && guardianLootTable.equals(key)) {
                LootPool.Builder pool = LootPool.lootPool()
                        .add(LootItem.lootTableItem(ModItems.guardian_spike))
                        .when(LootItemRandomChanceCondition.randomChance(1F));

                tableBuilder.withPool(pool);
            }

            if (source.isBuiltin() && elderGuardianLootTable.equals(key)) {
                LootPool.Builder pool = LootPool.lootPool()
                        .add(LootItem.lootTableItem(ModItems.elder_spike))
                        .when(LootItemRandomChanceCondition.randomChance(0.33F));

                tableBuilder.withPool(pool);
            }
        });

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
            ServerLevel abyssLevel = server.getLevel(ABYSS_OCEAN_KEY);
            if (abyssLevel != null) {
                var weatherData = abyssLevel.getWeatherData();
                if (!abyssLevel.players().isEmpty()) {
                    if (!abyssLevel.isRaining() || !abyssLevel.isThundering()) {
                        weatherData.setClearWeatherTime(0);
                        weatherData.setRainTime(6000);
                        weatherData.setThunderTime(6000);
                        weatherData.setRaining(true);
                        weatherData.setThundering(true);
                    }
                    nextLightningTicks--;
                    if (nextLightningTicks <= 0) {
                        RandomSource random = abyssLevel.getRandom();
                        nextLightningTicks = 100 + random.nextInt(1101);
                        for (ServerPlayer abyssPlayer : abyssLevel.players()) {
                            int offsetX = random.nextInt(97) - 48;
                            int offsetZ = random.nextInt(97) - 48;
                            if (Math.abs(offsetX) < 8 && Math.abs(offsetZ) < 8) {
                                offsetX += offsetX >= 0 ? 10 : -10;
                            }
                            int targetX = abyssPlayer.getBlockX() + offsetX;
                            int targetZ = abyssPlayer.getBlockZ() + offsetZ;
                            int surfaceY = abyssLevel.getHeight(Heightmap.Types.MOTION_BLOCKING, targetX, targetZ);
                            BlockPos strikePos = new BlockPos(targetX, surfaceY, targetZ);
                            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(abyssLevel, EntitySpawnReason.EVENT);
                            if (bolt != null) {
                                bolt.snapTo(Vec3.atBottomCenterOf(strikePos));
                                abyssLevel.addFreshEntity(bolt);
                            }
                        }
                    }
                } else if (abyssLevel.isRaining() || abyssLevel.isThundering()) {
                    weatherData.setRaining(false);
                    weatherData.setThundering(false);
                }
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int pieces = 0;
                for (EquipmentSlot slot : new EquipmentSlot[]{
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                }) {
                    if (player.getItemBySlot(slot).getItem() instanceof SharkboneArmorItem) {
                        pieces++;
                    }
                }

                AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
                AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
                AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
                AttributeInstance waterSpeed = player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);

                if (speed != null) {
                    speed.removeModifier(CURSE_SPEED_ID);
                }
                if (damage != null) {
                    damage.removeModifier(CURSE_DAMAGE_ID);
                }
                if (waterSpeed != null) {
                    waterSpeed.removeModifier(CURSE_WATER_SPEED_ID);
                }

                if (pieces == 0) {
                    if (armor != null) {
                        armor.removeModifier(WET_ARMOR_ID);
                    }
                    player.removeEffect(SHARKS_CURSE);
                    continue;
                }

                int tier = pieces >= 3 ? 2 : 1;
                boolean inWater = player.isInWater();

                if (inWater) {
                    if (speed != null) {
                        speed.addTransientModifier(new AttributeModifier(CURSE_SPEED_ID, 0.25 * tier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                    }
                    if (damage != null) {
                        damage.addTransientModifier(new AttributeModifier(CURSE_DAMAGE_ID, 3.0 * tier, AttributeModifier.Operation.ADD_VALUE));
                    }
                    if (waterSpeed != null) {
                        waterSpeed.addTransientModifier(new AttributeModifier(CURSE_WATER_SPEED_ID, 0.50 * tier, AttributeModifier.Operation.ADD_VALUE));
                    }
                    if (player.isSwimming()) {
                        Vec3 look = player.getLookAngle();
                        Vec3 vel = player.getDeltaMovement();
                        double boost = 0.045 * tier;
                        player.setDeltaMovement(vel.add(look.x * boost, look.y * boost, look.z * boost));
                        player.hurtMarked = true;
                    }
                } else {
                    if (speed != null) {
                        speed.addTransientModifier(new AttributeModifier(CURSE_SPEED_ID, -0.15 * tier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                    }
                    if (damage != null) {
                        damage.addTransientModifier(new AttributeModifier(CURSE_DAMAGE_ID, -2.0 * tier, AttributeModifier.Operation.ADD_VALUE));
                    }
                }
            }
        });
    }
}
