package com.example.vehiclemod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

public class VehicleMod implements ModInitializer {
	public static final String MOD_ID = "vehiclemod";

	public static final Map<VehicleType, EntityType<VehicleEntity>> ENTITIES = new EnumMap<>(VehicleType.class);
	public static final Map<VehicleType, Item> ITEMS = new EnumMap<>(VehicleType.class);
	public static final Map<TrailerType, EntityType<TrailerEntity>> TRAILER_ENTITIES = new EnumMap<>(TrailerType.class);
	public static final Map<TrailerType, Item> TRAILER_ITEMS = new EnumMap<>(TrailerType.class);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(VehicleActionPayload.ID, VehicleActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(VehicleActionPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			if (player.getVehicle() instanceof VehicleEntity vehicle && vehicle.getControllingPassenger() == player) {
				if (payload.action() == VehicleActionPayload.HORN) {
					vehicle.honk();
				} else if (payload.action() == VehicleActionPayload.LIGHTS) {
					vehicle.toggleLights();
					player.sendMessage(Text.translatable(vehicle.isLightsOn()
							? "message.vehiclemod.lights_on" : "message.vehiclemod.lights_off"), true);
				}
			}
		});

		for (VehicleType type : VehicleType.values()) {
			EntityType<VehicleEntity> entityType = Registry.register(
					Registries.ENTITY_TYPE,
					Identifier.of(MOD_ID, type.id),
					EntityType.Builder.<VehicleEntity>create((t, w) -> new VehicleEntity(t, w, type), SpawnGroup.MISC)
							.dimensions(type.hitbox(), type.height())
							.maxTrackingRange(10)
							.trackingTickInterval(1)
							.build(type.id));
			ENTITIES.put(type, entityType);

			Item item = Registry.register(
					Registries.ITEM,
					Identifier.of(MOD_ID, type.id),
					new VehicleItem(new Item.Settings().maxCount(1), type));
			ITEMS.put(type, item);
		}

		for (TrailerType type : TrailerType.values()) {
			EntityType<TrailerEntity> entityType = Registry.register(
					Registries.ENTITY_TYPE,
					Identifier.of(MOD_ID, type.id),
					EntityType.Builder.<TrailerEntity>create((t, w) -> new TrailerEntity(t, w, type), SpawnGroup.MISC)
							.dimensions(2.2f, type.height)
							.maxTrackingRange(10)
							.trackingTickInterval(1)
							.build(type.id));
			TRAILER_ENTITIES.put(type, entityType);

			Item item = Registry.register(
					Registries.ITEM,
					Identifier.of(MOD_ID, type.id),
					new TrailerItem(new Item.Settings().maxCount(1), type));
			TRAILER_ITEMS.put(type, item);
		}

		Registry.register(Registries.ITEM_GROUP, Identifier.of(MOD_ID, "vehicles"),
				FabricItemGroup.builder()
						.icon(() -> new ItemStack(ITEMS.get(VehicleType.SPORTS_CAR)))
						.displayName(Text.translatable("itemGroup.vehiclemod.vehicles"))
						.entries((context, entries) -> {
							ITEMS.values().forEach(entries::add);
							TRAILER_ITEMS.values().forEach(entries::add);
						})
						.build());
	}
}
