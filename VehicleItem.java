package com.example.vehiclemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VehicleItem extends Item {
	private final VehicleType type;

	public VehicleItem(Settings settings, VehicleType type) {
		super(settings);
		this.type = type;
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		if (world.isClient) return ActionResult.SUCCESS;

		PlayerEntity player = context.getPlayer();
		BlockPos pos = context.getBlockPos().offset(context.getSide());
		VehicleEntity vehicle = new VehicleEntity(VehicleMod.ENTITIES.get(type), world, type);
		float yaw = player != null ? player.getYaw() : 0f;
		vehicle.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0f);
		world.spawnEntity(vehicle);

		if (player == null || !player.isCreative()) context.getStack().decrement(1);
		return ActionResult.CONSUME;
	}
}
