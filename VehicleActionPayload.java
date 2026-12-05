package com.example.vehiclemod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> Server: Hupe (1) oder Licht umschalten (2). */
public record VehicleActionPayload(int action) implements CustomPayload {
	public static final int HORN = 1;
	public static final int LIGHTS = 2;

	public static final CustomPayload.Id<VehicleActionPayload> ID =
			new CustomPayload.Id<>(Identifier.of(VehicleMod.MOD_ID, "action"));
	public static final PacketCodec<ByteBuf, VehicleActionPayload> CODEC =
			PacketCodecs.INTEGER.xmap(VehicleActionPayload::new, VehicleActionPayload::action);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
