package com.example.vehiclemod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Anhaenger: haengt an einem LKW (Rechtsklick in der Naehe = ankoppeln, nochmal Rechtsklick = abkoppeln).
 * Die Folge-Logik laeuft auf Client UND Server, damit der Anhaenger beim Fahrer nicht verzoegert hinterherhinkt.
 */
public class TrailerEntity extends Entity {
	private static final TrackedData<Integer> TOWER = DataTracker.registerData(TrailerEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private final TrailerType trailerType;

	public TrailerEntity(EntityType<? extends TrailerEntity> type, World world, TrailerType trailerType) {
		super(type, world);
		this.trailerType = trailerType;
	}

	public TrailerType getTrailerType() {
		return trailerType;
	}

	public int getTowerId() {
		return dataTracker.get(TOWER);
	}

	private void setTowerId(int id) {
		dataTracker.set(TOWER, id);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(TOWER, -1);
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

	/** Wenn angekoppelt, simuliert der Client die Position selbst und ignoriert Server-Positionsupdates. */
	public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
		if (getTowerId() != -1) return;
		setPosition(x, y, z);
		setRotation(yaw, pitch);
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (getWorld().isClient) return ActionResult.SUCCESS;

		if (getTowerId() != -1) {
			setTowerId(-1);
			player.sendMessage(Text.translatable("message.vehiclemod.unhitched"), true);
			return ActionResult.CONSUME;
		}

		VehicleEntity best = null;
		double bestDist = Double.MAX_VALUE;
		List<VehicleEntity> trucks = getWorld().getEntitiesByClass(VehicleEntity.class, getBoundingBox().expand(10.0),
				v -> v.getVehicleType().shape == VehicleType.Shape.TRUCK && !isTowing(v));
		for (VehicleEntity truck : trucks) {
			double d = truck.squaredDistanceTo(this);
			if (d < bestDist) {
				bestDist = d;
				best = truck;
			}
		}
		if (best == null) {
			player.sendMessage(Text.translatable("message.vehiclemod.no_truck"), true);
			return ActionResult.CONSUME;
		}
		setTowerId(best.getId());
		player.sendMessage(Text.translatable("message.vehiclemod.hitched"), true);
		return ActionResult.CONSUME;
	}

	private boolean isTowing(VehicleEntity truck) {
		return !getWorld().getEntitiesByClass(TrailerEntity.class, truck.getBoundingBox().expand(25.0),
				t -> t.getTowerId() == truck.getId()).isEmpty();
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (isInvulnerableTo(source)) return false;
		if (!(source.getAttacker() instanceof PlayerEntity player)) return false;
		if (!getWorld().isClient && !isRemoved()) {
			if (!player.isCreative()) dropStack(new ItemStack(VehicleMod.TRAILER_ITEMS.get(trailerType)));
			discard();
		}
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		World world = getWorld();
		int id = getTowerId();
		Entity tower = id == -1 ? null : world.getEntityById(id);

		if (tower instanceof VehicleEntity truck && !truck.isRemoved()) {
			follow(truck);
			return;
		}
		if (!world.isClient && id != -1) setTowerId(-1); // LKW weg -> abgekoppelt

		double vy = (getVelocity().y - 0.08) * 0.98;
		setVelocity(0, vy, 0);
		move(MovementType.SELF, getVelocity());
	}

	private void follow(VehicleEntity truck) {
		Vec3d fwd = Vec3d.fromPolar(0, truck.getYaw());
		double hitchDist = truck.getVehicleType().length / 2.0 + 0.1;
		double hx = truck.getX() - fwd.x * hitchDist;
		double hz = truck.getZ() - fwd.z * hitchDist;

		double dx = hx - getX();
		double dz = hz - getZ();
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1.0e-4) return;
		double ux = dx / len;
		double uz = dz / len;

		double a = trailerType.hitchDistance();
		double tx = hx - ux * a;
		double tz = hz - uz * a;

		setYaw((float) Math.toDegrees(MathHelper.atan2(-ux, uz)));

		double vy = (getVelocity().y - 0.08) * 0.98;
		double mx = tx - getX();
		double mz = tz - getZ();
		if (mx * mx + mz * mz > 16.0) { // zu weit weg (Teleport/Ankoppeln) -> direkt hinsetzen
			setPosition(tx, getY(), tz);
			mx = 0;
			mz = 0;
		}
		setVelocity(0, vy, 0);
		move(MovementType.SELF, new Vec3d(mx, vy, mz));
	}
}
