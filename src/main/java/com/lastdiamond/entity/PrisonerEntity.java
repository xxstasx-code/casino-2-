package com.lastdiamond.entity;

import com.lastdiamond.ModItems;
import com.lastdiamond.SlotLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PrisonerEntity extends PathAwareEntity {
	public static final int SHACKLED = 0, FREE = 1, HIRED = 2;
	public static final int T_FOLLOW = 0, T_STAY = 1, T_GUARD = 2, T_COLLECT = 3;
	public static final int HIRE_COST = 20;

	private static final TrackedData<Integer> STATE = DataTracker.registerData(PrisonerEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> TASK = DataTracker.registerData(PrisonerEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(PrisonerEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
	private boolean debtCleared;

	public PrisonerEntity(EntityType<? extends PathAwareEntity> t, World w) {
		super(t, w);
		setPersistent();
		setAiDisabled(true);
	}

	public static DefaultAttributeContainer.Builder createAttrs() {
		return MobEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 30)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder b) {
		super.initDataTracker(b);
		b.add(STATE, SHACKLED);
		b.add(TASK, T_FOLLOW);
		b.add(OWNER, Optional.empty());
	}

	@Override
	protected void initGoals() {
		goalSelector.add(1, new SwimGoal(this));
		goalSelector.add(2, new MeleeAttackGoal(this, 1.2, true));
		goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
	}

	public int getState() { return dataTracker.get(STATE); }
	public int getTask() { return dataTracker.get(TASK); }
	public void setTask(int t) { dataTracker.set(TASK, t); }
	public UUID getOwnerUuid() { return dataTracker.get(OWNER).orElse(null); }
	public boolean isOwnedBy(Entity e) { return e != null && e.getUuid().equals(getOwnerUuid()); }
	public void setDebtCleared(boolean b) { debtCleared = b; }
	private PlayerEntity owner() { UUID u = getOwnerUuid(); return u == null ? null : getWorld().getPlayerByUuid(u); }

	public void recall(PlayerEntity o) { requestTeleport(o.getX(), o.getY(), o.getZ()); getNavigation().stop(); }

	public void joinChessClub() {
		if (getState() == HIRED) return;
		dataTracker.set(STATE, FREE);
		setAiDisabled(false);
		setCustomName(Text.translatable("entity.lastdiamond.prisoner.club"));
	}

	private void say(PlayerEntity p, String key, Object... a) { p.sendMessage(Text.translatable(key, a), true); }

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (getWorld().isClient) return ActionResult.SUCCESS;
		ItemStack held = player.getStackInHand(hand);
		switch (getState()) {
			case SHACKLED -> {
				if (held.isOf(ModItems.CELL_KEY)) {
					if (!debtCleared) say(player, "msg.lastdiamond.debt_first");
					else {
						held.decrement(1);
						dataTracker.set(STATE, FREE);
						setAiDisabled(false);
						say(player, "msg.lastdiamond.freed", HIRE_COST);
					}
				} else say(player, "msg.lastdiamond.shackled");
			}
			case FREE -> {
				if (held.isOf(ModItems.GOLDEN_CONTRACT)) { held.decrement(1); hire(player); }
				else if (SlotLogic.count(player) >= HIRE_COST) { SlotLogic.take(player, HIRE_COST); hire(player); }
				else if (getCustomName() != null) player.sendMessage(Text.translatable("msg.lastdiamond.club." + random.nextInt(2)), false);
				else say(player, "msg.lastdiamond.hire_hint", HIRE_COST);
			}
			default -> say(player, "msg.lastdiamond.hired_hint");
		}
		return ActionResult.SUCCESS;
	}

	private void hire(PlayerEntity p) {
		dataTracker.set(STATE, HIRED);
		dataTracker.set(OWNER, Optional.of(p.getUuid()));
		setTask(T_FOLLOW);
		setCustomName(null);
		say(p, "msg.lastdiamond.hired");
	}

	@Override
	public boolean damage(DamageSource s, float a) {
		if (getState() == SHACKLED && s.getAttacker() != null) return false;
		return super.damage(s, a);
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient || getState() != HIRED) return;
		PlayerEntity o = owner();
		if (o == null) return;
		int task = getTask();
		if (task == T_GUARD && getTarget() == null && age % 10 == 0) {
			List<MobEntity> l = getWorld().getEntitiesByClass(MobEntity.class, getBoundingBox().expand(12), m -> m instanceof Monster && m.isAlive());
			if (!l.isEmpty()) setTarget(l.get(0));
		}
		if (task != T_GUARD && getTarget() != null) setTarget(null);
		switch (task) {
			case T_FOLLOW -> follow(o, 3, 1.15);
			case T_STAY -> { if (!getNavigation().isIdle()) getNavigation().stop(); }
			case T_GUARD -> { if (getTarget() == null) follow(o, 6, 1.15); }
			case T_COLLECT -> collect(o);
		}
	}

	private void follow(PlayerEntity o, double near, double speed) {
		double d = squaredDistanceTo(o);
		if (d > 576) { recall(o); }
		else if (d > near * near) { if (age % 5 == 0) getNavigation().startMovingTo(o, speed); }
		else getNavigation().stop();
	}

	private void collect(PlayerEntity o) {
		List<ItemEntity> items = getWorld().getEntitiesByClass(ItemEntity.class, getBoundingBox().expand(14),
			i -> i.isAlive() && o.squaredDistanceTo(i) > 9);
		if (items.isEmpty()) { follow(o, 7, 1.1); return; }
		ItemEntity it = items.get(0);
		if (squaredDistanceTo(it) < 4) { it.setPosition(o.getX(), o.getY(), o.getZ()); it.setPickupDelay(0); }
		else if (age % 5 == 0) getNavigation().startMovingTo(it, 1.2);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound n) {
		super.writeCustomDataToNbt(n);
		n.putInt("State", getState());
		n.putInt("Task", getTask());
		n.putBoolean("Debt", debtCleared);
		if (getOwnerUuid() != null) n.putUuid("Owner", getOwnerUuid());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound n) {
		super.readCustomDataFromNbt(n);
		if (n.contains("State")) dataTracker.set(STATE, n.getInt("State"));
		if (n.contains("Task")) dataTracker.set(TASK, n.getInt("Task"));
		debtCleared = n.getBoolean("Debt");
		if (n.containsUuid("Owner")) dataTracker.set(OWNER, Optional.of(n.getUuid("Owner")));
		if (getState() == SHACKLED) setAiDisabled(true);
	}
}
