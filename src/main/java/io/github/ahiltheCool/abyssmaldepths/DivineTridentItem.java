package io.github.ahiltheCool.abyssmaldepths;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.component.AttackRange;
public class DivineTridentItem extends Item {
	private static final int RIPTIDE_COOLDOWN = 40;    // 2 seconds
	private static final int LIGHTNING_COOLDOWN = 40; // 5 seconds
	private static final int MIN_CHARGE = 7;          // half a second of aiming

	public DivineTridentItem(Item.Properties properties) {
		super(properties);
	}

	public static Item.Properties properties() {
		return new Item.Properties()
				.durability(2000)
				.component(DataComponents.WEAPON, new Weapon(1))
                .component(DataComponents.ATTACK_RANGE, new AttackRange(0.0F, 3.5F, 0.0F, 5.0F, 0.3F, 1.0F))
				.rarity(Rarity.EPIC)
				.fireResistant()
				.attributes(ItemAttributeModifiers.builder()
						// 30 damage = 15 hearts
						.add(Attributes.ATTACK_DAMAGE,
								new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 14.0, AttributeModifier.Operation.ADD_VALUE),
								EquipmentSlotGroup.MAINHAND)
						// 2 second left-click cooldown
						.add(Attributes.ATTACK_SPEED,
								new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.5, AttributeModifier.Operation.ADD_VALUE),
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
			if (other == stack) return;

			ItemStack extra = stack.copy();
			stack.setCount(0);
			player.drop(extra, false);
			return;
		}
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		// in water: hold to aim, release to launch
		if (player.isInWater()) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		// on land: instant lightning
		if (level instanceof ServerLevel serverLevel) {
			HitResult hit = ProjectileUtil.getHitResultOnViewVector(
					player, target -> !target.isSpectator() && target.isPickable(), 64.0);

			Vec3 strikePos = hit instanceof EntityHitResult entityHit
					? entityHit.getEntity().position()
					: hit.getLocation();

			LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.snapTo(strikePos);
				bolt.setCause((ServerPlayer) player);
				serverLevel.addFreshEntity(bolt);
			}
		}
		player.getCooldowns().addCooldown(stack, LIGHTNING_COOLDOWN);
		stack.hurtAndBreak(1, player, hand);
		return InteractionResult.SUCCESS;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.TRIDENT;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 72000;
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if (!(entity instanceof Player player)) return false;
		if (getUseDuration(stack, entity) - timeLeft < MIN_CHARGE) return false;
		if (!player.isInWater()) return false;

		Vec3 boost = player.getLookAngle().scale(3.0);
		player.push(boost.x * 1.25, boost.y * 1.5, boost.z);
		player.startAutoSpinAttack(20, 20.0F, stack);
		if (player.onGround()) {
			player.move(MoverType.SELF, new Vec3(0.0, 1.2, 0.0));
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1.0F, 1.0F);

		stack.hurtAndBreak(1, player, player.getUsedItemHand());
		return true;
	}
}