package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.fabric.api.networking.v1.ClientboundPlayChannelEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {
    public static<T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties setting){
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("abyssmaldepths", name));
        T item = itemFactory.apply(setting.setId(itemKey));

        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;

    }

    public static final Item elder_Spike = register("elder_spike", Item::new, new Item.Properties());
    public static final Item elder_Helm = register("elder_helm", Item::new, new Item.Properties());
    public static final Item guardian_Spike = register("guardian_spike", Item::new, new Item.Properties());
    public static final Item glow_Torch = register("glow_torch", Item::new, new Item.Properties());
    public static final Item glow_Crystal = register("glow_crystal", Item::new, new Item.Properties());
    public static final Item Key = register("key", Item::new, new Item.Properties());



    public static void initialize(){

    }
}
