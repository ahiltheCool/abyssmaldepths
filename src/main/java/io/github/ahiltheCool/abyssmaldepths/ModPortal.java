package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModPortal {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("abyssmaldepths", "abyss_portal");
    private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ID);
    private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, ID);

    public static final Block PORTAL = Registry.register(BuiltInRegistries.BLOCK, BLOCK_KEY,
            new AbyssPortalBlock(BlockBehaviour.Properties.of()
                    .setId(BLOCK_KEY)
                    .noCollision()
                    .forceSolidOn()
                    .strength(1.0F)
                    .lightLevel(state -> 11)));

    public static void initialize() {
        Registry.register(BuiltInRegistries.ITEM, ITEM_KEY,
                new BlockItem(PORTAL, new Item.Properties().setId(ITEM_KEY)));
    }
}