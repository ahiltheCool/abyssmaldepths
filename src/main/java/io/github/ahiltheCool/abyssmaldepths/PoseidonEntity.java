package io.github.ahiltheCool.abyssmaldepths;

import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PoseidonEntity extends Monster {
	private static final double AGGRO_RANGE = 50.0;

	private static final int NONE = 0, STAB = 1, SLAM = 2, ROAR = 3;
	// ticks, indexed by attack id (20 ticks = 1 second). These match the animations.
	private static final int[] LENGTH = {0, 24, 36, 40};
	private static final int[] HIT_TICK = {0, 11, 22, 10};

	private static final EntityDataAccessor<Integer> ATTACK =
			SynchedEntityData.defineId(PoseidonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> SWIM_CHASE =
			SynchedEntityData.defineId(PoseidonEntity.class, EntityDataSerializers.BOOLEAN);

	private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(
			Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("abyssmaldepths", "poseidon"));

	public final AnimationState stab = new AnimationState();
	public final AnimationState slam = new AnimationState();
	public final AnimationState roar = new AnimationState();
	public final AnimationState swim = new AnimationState();
	public final AnimationState hover = new AnimationState();

	private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
			Component.translatable("entity.abyssmaldepths.poseidon"),
			BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);

	private int attackTicks;
	private int cooldown = 40;

	public PoseidonEntity(EntityType<? extends PoseidonEntity> type, Level level) {
		super(type, level);
		this.xpReward = 500;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 400.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.FOLLOW_RANGE, AGGRO_RANGE)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ATTACK, NONE);
		builder.define(SWIM_CHASE, false);
	}

	// ---------- animations (client) ----------

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (ATTACK.equals(data)) {
			int attack = this.entityData.get(ATTACK);
			this.stab.animateWhen(attack == STAB, this.tickCount);
			this.slam.animateWhen(attack == SLAM, this.tickCount);
			this.roar.animateWhen(attack == ROAR, this.tickCount);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			boolean attacking = this.entityData.get(ATTACK) != NONE;
			boolean swimming = this.entityData.get(SWIM_CHASE);
			this.swim.animateWhen(!attacking && swimming, this.tickCount);
			this.hover.animateWhen(!attacking && !swimming, this.tickCount);
		}
	}

	// ---------- brain (server) ----------

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		// floats in water, falls on land
		this.setNoGravity(this.isInWater());
		this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());

		Player target = this.findTarget(level);
		this.setTarget(target);
		this.summonHelpers(level, target);
		if (this.cooldown > 0) this.cooldown--;

		int attack = this.entityData.get(ATTACK);

		if (target == null) {
			this.entityData.set(ATTACK, NONE);
			this.entityData.set(SWIM_CHASE, false);
			// gentle bob, only in water
			if (this.isInWater()) {
				this.setDeltaMovement(0, Math.sin(this.tickCount * 0.1) * 0.02, 0);
			}
			return;
		}

		// keeps turning during the wind-up, then commits, so the stab can be dodged
		if (attack == NONE || this.attackTicks < 8) this.face(target, attack);
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		double flat = Math.sqrt(dx * dx + dz * dz);
		double height = target.getY() - this.getY();

		if (attack != NONE) {
			// slow down, but don't slow the fall on land
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, this.isInWater() ? 0.5 : 1.0, 0.5));
			this.attackTicks++;
			if (this.attackTicks == HIT_TICK[attack]) this.strike(level, attack, target);
			if (this.attackTicks >= LENGTH[attack]) {
				this.entityData.set(ATTACK, NONE);
				this.cooldown = this.getHealth() < this.getMaxHealth() / 2 ? 15 : 30;
			}
			return;
		}

		if (this.cooldown == 0) {
			int choice = NONE;
			if (flat >= 3 && flat <= 6.5 && Math.abs(height) <= 1.5) choice = STAB;
			else if (flat <= 9 && Math.abs(height) <= 7) choice = SLAM;
				// while chasing you through water he swims instead of stopping to roar
			else if (this.distanceTo(target) <= 12 && !this.isWaterChase(target)) choice = ROAR;
			if (choice != NONE) {
				this.attackTicks = 0;
				this.entityData.set(SWIM_CHASE, false);
				this.entityData.set(ATTACK, choice);
				this.face(target, choice);
				return;
			}
		}

		this.chase(target, dx, dz, flat);
	}

	private int summonTimer;

	private void summonHelpers(ServerLevel level, Player target) {
		// only while fighting someone, at half health or lower
		if (target == null || this.getHealth() > this.getMaxHealth() / 2) return;
		if (++this.summonTimer < 140) return; // 140 ticks = 7 seconds
		this.summonTimer = 0;

		// stop at 12 nearby so the game doesn't lag
		int nearby = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
				this.getBoundingBox().inflate(32),
				mob -> {
					String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
					return id.equals("shark") || id.equals("swordfish");
				}).size();
		if (nearby >= 12) return;

		this.summonOne(level, target, "swordfish", 3);
		this.summonOne(level, target, "shark", -3);
	}

	private void summonOne(ServerLevel level, Player target, String name, double offset) {
		net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
				.getOptional(Identifier.fromNamespaceAndPath("abyssmaldepths", name))
				.ifPresent(type -> {
					var entity = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
					if (entity == null) return;
					entity.snapTo(this.getX() + offset, this.getY() + 1, this.getZ(), this.getYRot(), 0);
					if (entity instanceof net.minecraft.world.entity.Mob mob) mob.setTarget(target);
					level.addFreshEntity(entity);
				});
	}

	private int stuckTicks;

	private void chase(Player target, double dx, double dz, double flat) {
		// more than 30 blocks behind: teleport to the player if there is room
		if (this.distanceTo(target) > AGGRO_RANGE
				&& this.level().noCollision(this, this.getBoundingBox().move(target.position().subtract(this.position())))) {
			this.teleportTo(target.getX(), target.getY(), target.getZ());
			return;
		}

		boolean inWater = this.isInWater();
		double speed = inWater ? 0.2 : 0.35;
		// same height as the player, so the trident lines up
		double goalY = target.getY();
		if (target.isInWater()) goalY = this.submergedY(target, goalY);

		double vx = 0, vz = 0;
		if (flat > 5.0) {
			vx = dx / flat * speed;
			vz = dz / flat * speed;
		}
		// swims up and down in water, lets gravity work on land
		double vy = inWater
				? Math.max(-speed, Math.min(speed, (goalY - this.getY()) * 0.1))
				: this.getDeltaMovement().y;
		// rise over walls
		if (this.horizontalCollision) vy = speed;

		this.setDeltaMovement(vx, vy, vz);
		// swim animation only when he is in the water himself
		this.entityData.set(SWIM_CHASE, inWater && this.distanceTo(target) > 5.0F);

		// count how long he has been blocked
		this.stuckTicks = (this.horizontalCollision && flat > 5.0) ? this.stuckTicks + 1 : 0;

		if (this.stuckTicks >= 40) { // 2 seconds
			this.stuckTicks = 0;
			// only teleport if there's room for him there
			if (this.level().noCollision(this, this.getBoundingBox().move(target.position().subtract(this.position())))) {
				this.teleportTo(target.getX(), target.getY(), target.getZ());
			}
		}
	}

	// sinks him fully underwater when the water is at least 7 blocks deep
	private double submergedY(Player target, double normalY) {
		net.minecraft.core.BlockPos.MutableBlockPos pos = target.blockPosition().mutable();

		// go up to find the surface
		while (this.level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) {
			pos.move(0, 1, 0);
		}
		int surface = pos.getY();

		// check that the 7 blocks under the surface are all water
		for (int i = 1; i <= 7; i++) {
			pos.setY(surface - i);
			if (!this.level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) return normalY;
		}

		return Math.min(normalY, surface - 7.0);
	}

	private boolean isWaterChase(Player target) {
		return (this.isInWater() || target.isInWater()) && this.distanceTo(target) > 5.0F;
	}

	private void face(Player target, int attack) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
		// the trident is 1.44 blocks off centre, so turn until it lines up with the player
		if (attack == STAB) {
			double flat = Math.sqrt(dx * dx + dz * dz);
			yaw += (float) Math.toDegrees(Math.asin(Math.min(0.9, 1.44 / Math.max(flat, 0.1))));
		}
		this.setYRot(yaw);
		this.yBodyRot = yaw;
		this.yHeadRot = yaw;
	}

	private Player findTarget(ServerLevel level) {
		// once he is after someone, he doesn't give up
		if (this.getTarget() instanceof ServerPlayer current && current.level() == level
				&& current.isAlive() && !current.isCreative() && !current.isSpectator()) {
			return current;
		}

		Player best = null;
		double bestDistance = AGGRO_RANGE * AGGRO_RANGE;
		for (ServerPlayer player : level.players()) {
			if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
			double distance = this.distanceToSqr(player);
			if (distance <= bestDistance) {
				best = player;
				bestDistance = distance;
			}
		}
		return best;
	}

	// ---------- damage ----------

	private void strike(ServerLevel level, int attack, Player target) {
		if (attack == ROAR) this.heal(5.0F); // regains 5 HP with each roar

		Vec3 forward = Vec3.directionFromRotation(0, this.getYRot());

		for (ServerPlayer player : level.players()) {
			if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;

			Vec3 to = new Vec3(player.getX() - this.getX(), 0, player.getZ() - this.getZ());
			double flat = to.length();
			double height = player.getY() - this.getY();
			Vec3 away = flat < 0.01 ? forward : to.normalize();

			switch (attack) {
				case STAB -> {
					if (this.tridentTouches(player, forward)) {
						this.hit(level, player, 14.0F, forward.x, 0.3, forward.z);
					}
				}
				case SLAM -> {
					if (flat <= 10 && Math.abs(height) <= 8) {
						this.hit(level, player, 12.0F, away.x * 0.6, 0.9, away.z * 0.6);
					}
				}
				case ROAR -> {
					if (this.distanceTo(player) <= 12 && this.hasLineOfSight(player)) {
						this.hit(level, player, 8.0F, away.x * 1.8, 0.4, away.z * 1.8);
					}
				}
			}
		}
	}

	// where the trident is at the moment of the stab, matching the animation
	private boolean tridentTouches(Player player, Vec3 forward) {
		Vec3 left = new Vec3(forward.z, 0, -forward.x);
		Vec3 hand = this.position()
				.add(forward.scale(1.14))
				.add(left.scale(1.44))
				.add(0, 2.5, 0);
		Vec3 tip = hand.add(forward.scale(5.72)).add(0, -1.53, 0);
		AABB body = player.getBoundingBox().inflate(0.35);
		return body.contains(hand) || body.clip(hand, tip).isPresent();
	}

	private void hit(ServerLevel level, ServerPlayer player, float amount, double x, double y, double z) {
		DamageSource source = new DamageSource(
				level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DAMAGE), this);
		if (player.hurtServer(level, source, amount)) {
			player.push(x, y, z);
			player.hurtMarked = true; // sends the knockback to the client
		}
	}

	// ---------- loot ----------

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);
		this.spawnAtLocation(level, new ItemStack(ModItems.DIVINE_TRIDENT));
	}

	// ---------- boss bar ----------

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossBar.removePlayer(player);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}
}
