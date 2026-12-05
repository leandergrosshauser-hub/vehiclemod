package com.example.vehiclemod;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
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

public class TrailerRenderer extends EntityRenderer<TrailerEntity> {
	private static final Identifier TEXTURE = Identifier.of("minecraft", "textures/block/white_concrete.png");
	private static final int DARK = 0x1A1A1A;
	private static final int TAILLIGHT = 0xD00000;
	private static final float DECK = 0.75f; // Hoehe der Ladeflaeche

	private record Part(ModelPart model, int color) {}

	private final List<Part> parts = new ArrayList<>();

	public TrailerRenderer(EntityRendererFactory.Context ctx, TrailerType type) {
		super(ctx);
		this.shadowRadius = 1.2f;
		build(type);
	}

	private void add(int rgb, float fwd, float up, float side, float len, float h, float w) {
		add(rgb, fwd, up, side, len, h, w, 0f);
	}

	/** fwd/up/side = Mittelpunkt in Bloecken, len/h/w = Groesse, roll = Drehung um die Laengsachse in Grad. */
	private void add(int rgb, float fwd, float up, float side, float len, float h, float w, float rollDeg) {
		ModelData data = new ModelData();
		data.getRoot().addChild("p",
				ModelPartBuilder.create().uv(0, 0).cuboid(-w * 8f, -h * 8f, -len * 8f, w * 16f, h * 16f, len * 16f),
				ModelTransform.of(side * 16f, -up * 16f, -fwd * 16f, 0f, 0f, (float) Math.toRadians(rollDeg)));
		parts.add(new Part(TexturedModelData.of(data, 16, 16).createModel(), 0xFF000000 | rgb));
	}

	private void build(TrailerType t) {
		float L = t.length;
		float W = TrailerType.WIDTH;

		// Fahrgestell, Kupplungsdeichsel, Raeder, Ruecklichter
		add(DARK, 0, DECK - 0.1f, 0, L, 0.2f, W * 0.9f);
		add(DARK, L / 2f + 0.2f, DECK - 0.1f, 0, 0.5f, 0.15f, 0.3f);
		for (float a : new float[]{-L / 2f + 0.9f, -L / 2f + 2.0f}) {
			for (int s = -1; s <= 1; s += 2) add(DARK, a, 0.4f, s * (W / 2f - 0.1f), 0.8f, 0.8f, 0.3f);
		}
		for (int s = -1; s <= 1; s += 2) add(TAILLIGHT, -L / 2f, DECK + 0.05f, s * W * 0.4f, 0.06f, 0.15f, 0.3f);

		switch (t) {
			case CONTAINER -> {
				add(t.color, 0, DECK + 1.1f, 0, L - 0.2f, 2.2f, W);
				add(0x1E3A8A, -(L - 0.2f) / 2f, DECK + 1.1f, 0, 0.05f, 2.0f, W * 0.9f); // Tuer hinten
				for (float f = -L / 2f + 0.8f; f < L / 2f - 0.5f; f += 1.0f) {            // Rippen
					for (int s = -1; s <= 1; s += 2) add(0x1E3A8A, f, DECK + 1.1f, s * (W / 2f), 0.1f, 2.1f, 0.05f);
				}
			}
			case LOGS -> {
				float logLen = L - 0.3f;
				for (float f : new float[]{-L / 2f + 0.4f, L / 2f - 0.4f}) {
					for (int s = -1; s <= 1; s += 2) add(DARK, f, DECK + 0.6f, s * (W / 2f - 0.05f), 0.12f, 1.2f, 0.12f);
				}
				float[][] layers = {{0.25f, -0.75f, -0.25f, 0.25f, 0.75f}, {0.75f, -0.5f, 0f, 0.5f}, {1.25f, -0.25f, 0.25f}};
				for (float[] layer : layers) {
					for (int i = 1; i < layer.length; i++) {
						add(t.color, 0, DECK + layer[0], layer[i], logLen, 0.5f, 0.5f);
						add(0xC8A165, logLen / 2f + 0.01f, DECK + layer[0], layer[i], 0.02f, 0.4f, 0.4f);
						add(0xC8A165, -logLen / 2f - 0.01f, DECK + layer[0], layer[i], 0.02f, 0.4f, 0.4f);
					}
				}
			}
			case TANKER -> {
				float d = 1.8f;
				float a = d * 0.414f;
				float cy = DECK + d / 2f + 0.05f;
				for (float roll : new float[]{0f, 45f, 90f, 135f}) add(t.color, 0, cy, 0, L - 0.4f, a, d, roll);
				add(DARK, 0.5f, cy + d / 2f + 0.05f, 0, 0.5f, 0.1f, 0.5f);   // Domdeckel
				add(DARK, -L / 2f + 0.1f, DECK + 0.3f, 0, 0.2f, 0.3f, 0.3f);  // Ablassventil
			}
			case HAY -> {
				for (float f : new float[]{-1.9f, 0f, 1.9f}) {
					for (int s = -1; s <= 1; s += 2) add(t.color, f, DECK + 0.4f, s * 0.5f, 1.8f, 0.8f, 0.95f);
					add(t.color, f, DECK + 1.2f, 0, 1.8f, 0.8f, 1.0f);
					add(0x8B6B1E, f, DECK + 1.2f, 0, 1.85f, 0.82f, 0.1f); // Schnuer
				}
			}
			case GRAVEL -> {
				for (int s = -1; s <= 1; s += 2) {
					add(t.color, 0, DECK + 0.5f, s * (W / 2f - 0.05f), L - 0.2f, 1.0f, 0.1f);
					add(t.color, s * (L / 2f - 0.15f), DECK + 0.5f, 0, 0.1f, 1.0f, W);
				}
				add(0x8A8A8A, 0, DECK + 0.45f, 0, L - 0.5f, 0.9f, W - 0.3f);
				add(0x9A9A9A, 0, DECK + 1.0f, 0, L * 0.5f, 0.3f, W * 0.6f);
			}
			case CRATES -> {
				int i = 0;
				int[] shades = {0x92400E, 0xB45309, 0x78350F};
				for (float f : new float[]{2.1f, 0.8f, -0.5f, -1.8f}) {
					for (int s = -1; s <= 1; s += 2) add(shades[i++ % 3], f, DECK + 0.5f, s * 0.5f, 1.2f, 1.0f, 0.95f);
				}
				add(shades[0], 1.45f, DECK + 1.5f, 0, 1.2f, 1.0f, 0.95f);
				add(shades[2], 0.15f, DECK + 1.5f, 0, 1.2f, 1.0f, 0.95f);
				add(shades[1], 1.45f, DECK + 2.1f, 0, 1.0f, 0.6f, 0.8f);
			}
		}
	}

	@Override
	public void render(TrailerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - yaw));
		matrices.scale(-1.0f, -1.0f, 1.0f);
		VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutout(TEXTURE));
		for (Part p : parts) {
			p.model().render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, p.color());
		}
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(TrailerEntity entity) {
		return TEXTURE;
	}
}
