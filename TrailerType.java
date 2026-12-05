package com.example.vehiclemod;

public enum TrailerType {
	//            id                 length height color
	CONTAINER("container_trailer", 6.5f, 3.0f, 0x2563EB),
	LOGS     ("log_trailer",       6.5f, 2.2f, 0x6B4F2A),
	TANKER   ("tanker_trailer",    6.5f, 2.7f, 0xCBD5E1),
	HAY      ("hay_trailer",       6.0f, 2.4f, 0xD9B44A),
	GRAVEL   ("gravel_trailer",    5.5f, 2.0f, 0xF59E0B),
	CRATES   ("crate_trailer",     6.0f, 2.8f, 0x92400E);

	public static final float WIDTH = 2.1f;

	public final String id;
	public final float length;
	public final float height;
	public final int color;

	TrailerType(String id, float length, float height, int color) {
		this.id = id;
		this.length = length;
		this.height = height;
		this.color = color;
	}

	/** Abstand Mittelpunkt -> Kupplung vorne. */
	public float hitchDistance() {
		return length / 2f + 0.45f;
	}
}
