package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DivineTridentItem extends Item {
	public DivineTridentItem(Item.Properties properties) {
		super(properties);
	}

	// a normal trident does 9 damage, this does 10
	public static Item.Properties properties() {
		return new Item.Properties()
				.durability(2000) // this also makes it unstackable
				.component(DataComponents.WEAPON, new Weapon(1)) // each hit uses 1 durability
				.rarity(Rarity.EPIC)
				.fireResistant()
				.attributes(ItemAttributeModifiers.builder()
						.add(Attributes.ATTACK_DAMAGE,
								new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 14.0, AttributeModifier.Operation.ADD_VALUE),
								EquipmentSlotGroup.MAINHAND)
						.add(Attributes.ATTACK_SPEED,
								new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9, AttributeModifier.Operation.ADD_VALUE),
								EquipmentSlotGroup.MAINHAND)
						.build());
	}

	// only one per inventory: any extra gets dropped on the ground
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (!(entity instanceof Player player)) return;

		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack other = player.getInventory().getItem(i);
			if (!other.is(this)) continue;
			if (other == stack) return; // this is the first one, so keep it

			ItemStack extra = stack.copy();
			stack.setCount(0);
			player.drop(extra, false);
			return;
		}
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (player.isInWater()) {
			// riptide: launch where you are looking (runs on client and server)
			Vec3 boost = player.getLookAngle().scale(3.0);
			player.push(boost.x, boost.y, boost.z);
			player.startAutoSpinAttack(20, 20.0F, stack);
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.getCooldowns().addCooldown(stack, 20);
			stack.hurtAndBreak(1, player, hand);
			return InteractionResult.SUCCESS;
		}

		// on land: lightning on the block you are looking at, in any weather
		HitResult hit = player.pick(64.0, 0.0F, false);
		// aiming at the sky strikes 64 blocks out, so a right-click always does something

		if (level instanceof ServerLevel serverLevel) {
			LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.snapTo(hit.getLocation());
				bolt.setCause((ServerPlayer) player);
				serverLevel.addFreshEntity(bolt);
			}
		}
		player.getCooldowns().addCooldown(stack, 30);
		stack.hurtAndBreak(1, player, hand);
		return InteractionResult.SUCCESS;
	}
}
