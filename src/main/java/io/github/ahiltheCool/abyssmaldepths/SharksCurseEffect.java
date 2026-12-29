package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SharksCurseEffect extends MobEffect {
    private static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath("abyssmaldepths", "sharks_curse_speed");
    private static final Identifier DAMAGE_ID = Identifier.fromNamespaceAndPath("abyssmaldepths", "sharks_curse_damage");

    public SharksCurseEffect() {
        super(MobEffectCategory.NEUTRAL, 0x3B5B6D);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        int mult = amplifier + 1;
        boolean inWater = entity.isInWater();

        double speedVal = inWater ? (0.20 * mult) : (-0.15 * mult);
        double damageVal = inWater ? (3.0 * mult) : (-4.0 * mult);

        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_ID);
            speed.addTransientModifier(new AttributeModifier(SPEED_ID, speedVal, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }

        AttributeInstance damage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(DAMAGE_ID);
            damage.addTransientModifier(new AttributeModifier(DAMAGE_ID, damageVal, AttributeModifier.Operation.ADD_VALUE));
        }

        return true;
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributeMap) {
        super.removeAttributeModifiers(attributeMap);
        AttributeInstance speed = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_ID);
        }
        AttributeInstance damage = attributeMap.getInstance(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(DAMAGE_ID);
        }
    }
}
