package com.example.vehiclemod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VehicleEntity extends Entity {
	private static final TrackedData<Boolean> LIGHTS = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private final VehicleType vehicleType;
	private long lastHonk;
	private float speed; // Bloecke pro Tick, negativ = rueckwaerts

	public VehicleEntity(EntityType<? extends VehicleEntity> type, World world, VehicleType vehicleType) {
		super(type, world);
		this.vehicleType = vehicleType;
	}

	public boolean isLightsOn() {
		return dataTracker.get(LIGHTS);
	}

	public void toggleLights() {
		dataTracker.set(LIGHTS, !isLightsOn());
	}

	public void honk() {
		World w = getWorld();
		if (w.isClient || w.getTime() - lastHonk < 8) return;
		lastHonk = w.getTime();
		float pitch = switch (vehicleType.shape) {
			case TRUCK -> 0.5f;
			case SUV -> 0.7f;
			case CAR -> 0.85f;
			case SPORTS -> 1.0f;
		};
		w.playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(),
				SoundCategory.NEUTRAL, 3.0f, pitch);
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(LIGHTS, false);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
	}

	@Override
	public boolean canHit() {
		return !isRemoved();
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (player.isSneaking()) return ActionResult.PASS;
		if (getWorld().isClient) return ActionResult.SUCCESS;
		return player.startRiding(this) ? ActionResult.CONSUME : ActionResult.PASS;
	}

	/** Schlagen mit der Hand = Fahrzeug einsammeln. */
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (isInvulnerableTo(source)) return false;
		if (!(source.getAttacker() instanceof PlayerEntity player)) return false;
		if (!getWorld().isClient && !isRemoved()) {
			if (!player.isCreative()) dropStack(new ItemStack(VehicleMod.ITEMS.get(vehicleType)));
			discard();
		}
		return true;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return getPassengerList().size() < vehicleType.seats;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof PlayerEntity player ? player : null;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater updater) {
		if (!hasPassenger(passenger)) return;
		int index = getPassengerList().indexOf(passenger);
		int row = index / 2;
		int col = index % 2; // 0 = links (Fahrer), 1 = rechts

		Vec3d forward = Vec3d.fromPolar(0, getYaw());
		Vec3d right = new Vec3d(-forward.z, 0, forward.x);
		double f = vehicleType.seatForward() - row * 0.9;
		double s = col == 0 ? -0.4 : 0.4;

		updater.accept(passenger,
				getX() + forward.x * f + right.x * s,
				getY() + vehicleType.seatY(),
				getZ() + forward.z * f + right.z * s);
	}

	@Override
	public void tick() {
		super.tick();
		if (!isLogicalSideForUpdatingMovement()) return;

		VehicleType t = vehicleType;
		LivingEntity driver = getControllingPassenger();
		float throttle = driver != null ? driver.forwardSpeed : 0f;
		float steer = driver != null ? driver.sidewaysSpeed : 0f;

		// Gas / Bremse / Rueckwaerts
		if (throttle > 0) {
			speed += t.accel * throttle;
		} else if (throttle < 0) {
			speed += (speed > 0 ? t.accel * 2.5f : t.accel * 0.6f) * throttle;
		} else {
			speed *= driver != null ? 0.97f : 0.85f;
		}
		speed = MathHelper.clamp(speed, -t.maxSpeed * 0.3f, t.maxSpeed);
		if (Math.abs(speed) < 0.004f) speed = 0f;

		// Lenken (nur bei Bewegung, bei hohem Tempo etwas traeger)
		if (steer != 0 && Math.abs(speed) > 0.02f) {
			float factor = Math.min(1f, Math.abs(speed) / 0.25f);
			float highSpeedPenalty = 1f - 0.5f * (Math.abs(speed) / t.maxSpeed);
			setYaw(getYaw() - Math.signum(steer) * Math.signum(speed) * t.turn * factor * highSpeedPenalty);
		}

		Vec3d dir = Vec3d.fromPolar(0, getYaw());
		double vy = (getVelocity().y - 0.08) * 0.98;

		// Automatisch ueber 1-Block-Stufen huepfen
		if (horizontalCollision && isOnGround() && Math.abs(speed) > 0.05f) {
			double s = Math.signum(speed) * 0.5;
			Box ahead = getBoundingBox().offset(dir.x * s, 1.05, dir.z * s);
			if (getWorld().isSpaceEmpty(this, ahead)) {
				vy = 0.42;
			} else {
				speed *= 0.4f;
			}
		}

		setVelocity(dir.x * speed, vy, dir.z * speed);
		move(MovementType.SELF, getVelocity());
	}
}
