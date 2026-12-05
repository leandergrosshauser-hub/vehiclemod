package com.example.vehiclemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TrailerItem extends Item {
	private final TrailerType type;

	public TrailerItem(Settings settings, TrailerType type) {
		super(settings);
		this.type = type;
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		if (world.isClient) return ActionResult.SUCCESS;

		PlayerEntity player = context.getPlayer();
		BlockPos pos = context.getBlockPos().offset(context.getSide());
		TrailerEntity trailer = new TrailerEntity(VehicleMod.TRAILER_ENTITIES.get(type), world, type);
		float yaw = player != null ? player.getYaw() : 0f;
		trailer.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0f);
		world.spawnEntity(trailer);

		if (player == null || !player.isCreative()) context.getStack().decrement(1);
		return ActionResult.CONSUME;
	}
}
