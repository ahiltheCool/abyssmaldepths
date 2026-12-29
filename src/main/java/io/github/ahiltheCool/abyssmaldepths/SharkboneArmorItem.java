package io.github.ahiltheCool.abyssmaldepths;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.GeckoLibUtil;
import com.google.common.base.Suppliers;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class SharkboneArmorItem extends Item implements GeoItem {
    private static final Identifier WET_ARMOR_ID = Identifier.fromNamespaceAndPath("abyssmaldepths", "sharkbone_wet_armor");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SharkboneArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private final Supplier<GeoArmorRenderer<SharkboneArmorItem, ?>> renderer = Suppliers.memoize(() ->
                    new GeoArmorRenderer<SharkboneArmorItem, HumanoidRenderState>(
                            new GeoModel<>() {
                                @Override
                                public Identifier getModelResource(GeoRenderState renderState) {
                                    return Identifier.fromNamespaceAndPath("abyssmaldepths", "sharkbone_armor");
                                }

                                @Override
                                public Identifier getTextureResource(GeoRenderState renderState) {
                                    return Identifier.fromNamespaceAndPath("abyssmaldepths", "textures/armor/sharkbone_armor.png");
                                }

                                @Override
                                public Identifier getAnimationResource(SharkboneArmorItem animatable) {
                                    return Identifier.fromNamespaceAndPath("abyssmaldepths", "sharkbone_armor");
                                }
                            }
                    )
            );

            @Override
            public @Nullable GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack itemStack, EquipmentSlot equipmentSlot) {
                return this.renderer.get();
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("idle_controller", state -> state.setAndContinue(RawAnimation.begin().thenLoop("idle"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof Player player) || slot == null || !slot.isArmor()) {
            return;
        }

        int pieces = 0;
        EquipmentSlot firstSlot = null;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (player.getItemBySlot(s).getItem() instanceof SharkboneArmorItem) {
                pieces++;
                if (firstSlot == null) {
                    firstSlot = s;
                }
            }
        }

        if (slot != firstSlot || pieces == 0) {
            return;
        }

        AttributeInstance armorAttr = player.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(WET_ARMOR_ID);
            if (player.isInWaterOrRain()) {
                armorAttr.addTransientModifier(new AttributeModifier(WET_ARMOR_ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        int amplifier = pieces >= 3 ? 1 : 0;
        player.addEffect(new MobEffectInstance(Main.SHARKS_CURSE, 25, amplifier, false, false, true));
    }
}
