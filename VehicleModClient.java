package com.example.vehiclemod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VehicleModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		for (VehicleType type : VehicleType.values()) {
			EntityRendererRegistry.register(VehicleMod.ENTITIES.get(type), ctx -> new VehicleRenderer(ctx, type));
		}
		for (TrailerType type : TrailerType.values()) {
			EntityRendererRegistry.register(VehicleMod.TRAILER_ENTITIES.get(type), ctx -> new TrailerRenderer(ctx, type));
		}

		KeyBinding hornKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.vehiclemod.horn", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.category.vehiclemod"));
		KeyBinding lightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.vehiclemod.lights", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.category.vehiclemod"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) return;
			boolean inVehicle = client.player.getVehicle() instanceof VehicleEntity;
			while (hornKey.wasPressed()) {
				if (inVehicle) ClientPlayNetworking.send(new VehicleActionPayload(VehicleActionPayload.HORN));
			}
			while (lightKey.wasPressed()) {
				if (inVehicle) ClientPlayNetworking.send(new VehicleActionPayload(VehicleActionPayload.LIGHTS));
			}
		});
	}
}
