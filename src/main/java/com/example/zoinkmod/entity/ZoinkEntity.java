package com.example.zoinkmod.entity;

import java.util.EnumSet;
import java.util.UUID;

import com.example.zoinkmod.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Зоинк. Вылупляется из яйца малышом (вполовину меньше) и через 20 минут вырастает.
 * Чтобы приручить, надо по очереди надеть на него все три части фурри-костюма (ПКМ с предметом в руке).
 * Ручной Зоинк ходит за хозяином. ПКМ пустой рукой: остаться на месте или идти за тобой.
 */
public class ZoinkEntity extends PathfinderMob {
	public static final int HEAD = 1;
	public static final int PAWS = 2;
	public static final int HEADPHONES = 4;
	public static final int ALL_PARTS = HEAD | PAWS | HEADPHONES;

	/** Сколько тиков малыш растёт: 24000 = 20 минут, как у нюхача. */
	public static final int BABY_TICKS = 24000;

	private static final EntityDataAccessor<Integer> COSTUME = SynchedEntityData.defineId(ZoinkEntity.class, EntityDataSerializers.INT);

	private UUID ownerUuid;
	private boolean staying;
	private int growTicks;

	public ZoinkEntity(EntityType<? extends ZoinkEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(COSTUME, 0);
	}

	public int getCostume() {
		return this.entityData.get(COSTUME);
	}

	public boolean isTamed() {
		return this.ownerUuid != null;
	}

	public boolean isStaying() {
		return this.staying;
	}

	public Player getOwner() {
		return this.ownerUuid == null ? null : this.level().getPlayerByUUID(this.ownerUuid);
	}

	/** Делает Зоинка малышом: он вдвое меньше и вырастет сам. */
	public void makeBaby() {
		this.growTicks = BABY_TICKS;
		updateScale();
	}

	public boolean isBabyZoink() {
		return this.growTicks > 0;
	}

	private void updateScale() {
		AttributeInstance scale = this.getAttribute(Attributes.SCALE);
		if (scale != null) {
			scale.setBaseValue(this.growTicks > 0 ? 0.5 : 1.0);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide() && this.growTicks > 0) {
			this.growTicks--;
			if (this.growTicks == 0) {
				updateScale();
				if (this.level() instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.0, getZ(), 12, 0.6, 0.6, 0.6, 0.02);
				}
			}
		}
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return !isTamed();
	}

	private static int costumeBit(ItemStack stack) {
		if (stack.is(ModItems.FURRY_HEAD)) {
			return HEAD;
		}
		if (stack.is(ModItems.FURRY_PAWS)) {
			return PAWS;
		}
		if (stack.is(ModItems.CAT_EAR_HEADPHONES)) {
			return HEADPHONES;
		}
		return 0;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		int bit = costumeBit(stack);

		if (bit != 0) {
			int current = getCostume();
			if ((current & bit) != 0) {
				return InteractionResult.PASS;
			}

			if (!this.level().isClientSide()) {
				int updated = current | bit;
				this.entityData.set(COSTUME, updated);
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 0.8F, 1.6F);

				if (updated == ALL_PARTS && !isTamed()) {
					this.ownerUuid = player.getUUID();
					this.staying = false;
					this.setPersistenceRequired();
					if (this.level() instanceof ServerLevel serverLevel) {
						serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.0, getZ(), 8, 0.6, 0.6, 0.6, 0.02);
					}
					player.displayClientMessage(Component.translatable("message.zoinkmod.tamed"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (isTamed() && player.getUUID().equals(this.ownerUuid) && stack.isEmpty()) {
			if (!this.level().isClientSide()) {
				this.staying = !this.staying;
				player.displayClientMessage(Component.translatable(this.staying ? "message.zoinkmod.stay" : "message.zoinkmod.follow"), true);
			}
			return InteractionResult.SUCCESS;
		}

		return super.mobInteract(player, hand);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Costume", getCostume());
		output.putBoolean("Staying", this.staying);
		output.putInt("GrowTicks", this.growTicks);
		if (this.ownerUuid != null) {
			output.putString("Owner", this.ownerUuid.toString());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(COSTUME, input.getIntOr("Costume", 0));
		this.staying = input.getBooleanOr("Staying", false);
		this.growTicks = input.getIntOr("GrowTicks", 0);
		updateScale();
		String owner = input.getStringOr("Owner", "");
		this.ownerUuid = null;
		if (!owner.isEmpty()) {
			try {
				this.ownerUuid = UUID.fromString(owner);
			} catch (IllegalArgumentException ignored) {
				this.ownerUuid = null;
			}
		}
	}

	/** Ручной Зоинк идёт за хозяином, если не велено стоять. */
	private static class FollowOwnerGoal extends Goal {
		private final ZoinkEntity zoink;
		private final double speed;
		private Player owner;
		private int recalc;

		FollowOwnerGoal(ZoinkEntity zoink, double speed) {
			this.zoink = zoink;
			this.speed = speed;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.zoink.staying) {
				return false;
			}
			Player found = this.zoink.getOwner();
			if (found == null || found.isSpectator() || this.zoink.distanceToSqr(found) < 36.0) {
				return false;
			}
			this.owner = found;
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			return !this.zoink.staying && this.owner != null && this.owner.isAlive() && this.zoink.distanceToSqr(this.owner) > 9.0;
		}

		@Override
		public void start() {
			this.recalc = 0;
		}

		@Override
		public void tick() {
			this.zoink.getLookControl().setLookAt(this.owner, 10.0F, this.zoink.getMaxHeadXRot());
			if (--this.recalc <= 0) {
				this.recalc = 10;
				if (this.zoink.distanceToSqr(this.owner) > 576.0) {
					// Далеко отстал (24+ блоков): перескакиваем к хозяину.
					this.zoink.setPos(this.owner.getX(), this.owner.getY(), this.owner.getZ());
					this.zoink.getNavigation().stop();
				} else {
					this.zoink.getNavigation().moveTo(this.owner, this.speed);
				}
			}
		}

		@Override
		public void stop() {
			this.owner = null;
			this.zoink.getNavigation().stop();
		}
	}
}
