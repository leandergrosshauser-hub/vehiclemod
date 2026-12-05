package com.example.vehiclemod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.ArrayList;
import java.util.List;

/**
 * Zeichnet die Fahrzeuge aus einfachen Boxen (kein Blockbench-Modell noetig).
 * Die Farben kommen per Tint auf eine einfarbig weisse Vanilla-Textur.
 */
public class VehicleRenderer extends EntityRenderer<VehicleEntity> {
	private static final Identifier TEXTURE = Identifier.of("minecraft", "textures/block/white_concrete.png");
	private static final int GLASS = 0x8EC5E8;
	private static final int DARK = 0x1A1A1A;
	private static final int HEADLIGHT = 0xFFF3B0;
	private static final int TAILLIGHT = 0xD00000;

	private record Part(ModelPart model, int color) {}

	private record LightPart(ModelPart model, boolean head) {}

	private final List<Part> parts = new ArrayList<>();
	private final List<LightPart> lights = new ArrayList<>();
	private final List<ModelPart> beams = new ArrayList<>();

	public VehicleRenderer(EntityRendererFactory.Context ctx, VehicleType type) {
		super(ctx);
		this.shadowRadius = 1.0f;
		build(type);
	}

	/** fwd/up/side = Mittelpunkt in Bloecken (fwd positiv = nach vorne), len/h/w = Groesse in Bloecken. */
	private void add(int rgb, float fwd, float up, float side, float len, float h, float w) {
		ModelData data = new ModelData();
		data.getRoot().addChild("p",
				ModelPartBuilder.create().uv(0, 0).cuboid(-w * 8f, -h * 8f, -len * 8f, w * 16f, h * 16f, len * 16f),
				ModelTransform.pivot(side * 16f, -up * 16f, -fwd * 16f));
		parts.add(new Part(TexturedModelData.of(data, 16, 16).createModel(), 0xFF000000 | rgb));
	}

	private ModelPart box(float fwd, float up, float side, float len, float h, float w) {
		ModelData data = new ModelData();
		data.getRoot().addChild("p",
				ModelPartBuilder.create().uv(0, 0).cuboid(-w * 8f, -h * 8f, -len * 8f, w * 16f, h * 16f, len * 16f),
				ModelTransform.pivot(side * 16f, -up * 16f, -fwd * 16f));
		return TexturedModelData.of(data, 16, 16).createModel();
	}

	/** Scheinwerfer (head = true) bzw. Ruecklicht; leuchtet, wenn das Licht an ist. */
	private void addLight(boolean head, float fwd, float up, float side, float len, float h, float w) {
		lights.add(new LightPart(box(fwd, up, side, len, h, w), head));
		if (head) beams.add(box(fwd + 2.5f, up, side, 5.0f, 0.3f, 0.3f));
	}

	private void wheel(float fwd, float side, float radius) {
		add(DARK, fwd, radius, side, radius * 2f, radius * 2f, 0.3f);
	}

	private void build(VehicleType t) {
		float L = t.length;
		float W = t.width;

		if (t.shape == VehicleType.Shape.TRUCK) {
			float cabLen = 1.7f;
			float cargoLen = L - cabLen - 0.1f;
			int cargoColor = t == VehicleType.SEMI_TRUCK ? 0x94A3B8 : 0xF1F5F9;

			add(DARK, 0, 0.5f, 0, L, 0.25f, W * 0.8f);                                  // Chassis
			add(t.color, L / 2f - cabLen / 2f, 0.55f + 0.725f, 0, cabLen, 1.45f, W);       // Fahrerhaus
			add(GLASS, L / 2f - 0.02f, 1.55f, 0, 0.06f, 0.6f, W * 0.8f);                   // Windschutzscheibe
			add(cargoColor, -L / 2f + cargoLen / 2f, 1.6f, 0, cargoLen, 2.0f, W);          // Laderaum
			for (int s = -1; s <= 1; s += 2) {
				addLight(true, L / 2f, 0.85f, s * W * 0.33f, 0.06f, 0.18f, 0.3f);
				addLight(false, -L / 2f, 0.8f, s * W * 0.35f, 0.06f, 0.18f, 0.3f);
				add(DARK, L / 2f - cabLen - 0.15f, 2.0f, s * W * 0.4f, 0.12f, 1.2f, 0.12f); // Auspuff
			}
			float[] axles = t == VehicleType.SEMI_TRUCK
					? new float[]{L / 2f - 1.0f, -L / 2f + 2.2f, -L / 2f + 1.0f}
					: new float[]{L / 2f - 1.0f, -L / 2f + 1.1f};
			for (float a : axles) {
				for (int s = -1; s <= 1; s += 2) wheel(a, s * (W / 2f - 0.1f), 0.45f);
			}
			return;
		}

		boolean sports = t.shape == VehicleType.Shape.SPORTS;
		boolean suv = t.shape == VehicleType.Shape.SUV;
		float gc = 0.25f;
		float bh = sports ? 0.4f : suv ? 0.7f : 0.55f;
		float ch = sports ? 0.45f : suv ? 0.6f : 0.7f;
		float cl = L * (sports ? 0.42f : suv ? 0.7f : 0.55f);
		float cf = -L * 0.05f;

		add(t.color, 0, gc + bh / 2f, 0, L, bh, W);                          // Karosserie
		add(GLASS, cf, gc + bh + ch / 2f, 0, cl, ch, W * 0.88f);             // Kabine (Glas)
		add(t.color, cf, gc + bh + ch + 0.03f, 0, cl * 0.95f, 0.06f, W * 0.9f); // Dach

		for (int s = -1; s <= 1; s += 2) {
			addLight(true, L / 2f, gc + bh * 0.6f, s * W * 0.3f, 0.06f, 0.12f, 0.3f);
			addLight(false, -L / 2f, gc + bh * 0.6f, s * W * 0.3f, 0.06f, 0.12f, 0.3f);
			for (float a : new float[]{L / 2f - 0.75f, -L / 2f + 0.75f}) {
				wheel(a, s * (W / 2f - 0.1f), 0.32f);
			}
			if (sports) add(DARK, -L / 2f + 0.15f, gc + bh + 0.15f, s * W * 0.3f, 0.06f, 0.3f, 0.06f); // Spoiler-Streben
		}
		if (sports) add(DARK, -L / 2f + 0.15f, gc + bh + 0.3f, 0, 0.25f, 0.05f, W * 0.9f);              // Spoiler
	}

	@Override
	public void render(VehicleEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - yaw));
		matrices.scale(-1.0f, -1.0f, 1.0f);
		VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutout(TEXTURE));
		for (Part p : parts) {
			p.model().render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, p.color());
		}
		boolean on = entity.isLightsOn();
		for (LightPart lp : lights) {
			int color = on ? (lp.head() ? 0xFFFFE8 : 0xFF2A2A) : (lp.head() ? 0xBDB58A : 0x6E0000);
			int lightCoords = on ? LightmapTextureManager.MAX_LIGHT_COORDINATE : light;
			lp.model().render(matrices, consumer, lightCoords, OverlayTexture.DEFAULT_UV, 0xFF000000 | color);
		}
		if (on) {
			MinecraftClient mc = MinecraftClient.getInstance();
			boolean ownFirstPerson = mc.player != null && mc.player.getVehicle() == entity
					&& mc.options.getPerspective().isFirstPerson();
			if (!ownFirstPerson) {
				VertexConsumer translucent = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE));
				for (ModelPart beam : beams) {
					beam.render(matrices, translucent, LightmapTextureManager.MAX_LIGHT_COORDINATE,
							OverlayTexture.DEFAULT_UV, 0x30FFF3B0);
				}
			}
		}
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(VehicleEntity entity) {
		return TEXTURE;
	}
}
