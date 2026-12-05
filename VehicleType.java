package com.example.vehiclemod;

public enum VehicleType {
	//          id            shape         color     maxSpeed accel   turn  seats length width
	CITY_CAR  ("city_car",   Shape.CAR,    0xD62828, 0.65f,   0.030f, 4.5f, 2,    2.8f,  1.5f),
	SEDAN     ("sedan",      Shape.CAR,    0x1D4ED8, 0.80f,   0.035f, 4.0f, 4,    3.8f,  1.7f),
	SUV       ("suv",        Shape.SUV,    0x2E7D32, 0.70f,   0.030f, 3.6f, 4,    3.9f,  1.8f),
	MUSCLE_CAR("muscle_car", Shape.SPORTS, 0x1F1F1F, 1.00f,   0.045f, 3.6f, 2,    4.0f,  1.8f),
	SPORTS_CAR("sports_car", Shape.SPORTS, 0xFACC15, 1.15f,   0.055f, 3.4f, 2,    3.8f,  1.8f),
	SUPERCAR  ("supercar",   Shape.SPORTS, 0xFF5A00, 1.35f,   0.070f, 3.0f, 2,    4.0f,  1.9f),
	BOX_TRUCK ("box_truck",  Shape.TRUCK,  0xC62828, 0.50f,   0.020f, 2.6f, 2,    6.0f,  2.1f),
	SEMI_TRUCK("semi_truck", Shape.TRUCK,  0x1565C0, 0.55f,   0.022f, 2.2f, 2,    8.0f,  2.2f);

	public enum Shape { CAR, SUV, SPORTS, TRUCK }

	public final String id;
	public final Shape shape;
	public final int color;
	public final float maxSpeed;   // Bloecke pro Tick (1.0 = 20 Bloecke/Sekunde)
	public final float accel;
	public final float turn;       // Grad pro Tick bei voller Lenkung
	public final int seats;
	public final float length;
	public final float width;

	VehicleType(String id, Shape shape, int color, float maxSpeed, float accel, float turn, int seats, float length, float width) {
		this.id = id;
		this.shape = shape;
		this.color = color;
		this.maxSpeed = maxSpeed;
		this.accel = accel;
		this.turn = turn;
		this.seats = seats;
		this.length = length;
		this.width = width;
	}

	public float hitbox() {
		return Math.min(2.8f, Math.max(1.6f, length * 0.6f));
	}

	public float height() {
		return switch (shape) {
			case TRUCK -> 2.6f;
			case SUV -> 1.9f;
			case SPORTS -> 1.3f;
			case CAR -> 1.6f;
		};
	}

	/** Hoehe des Sitzes relativ zum Boden (negativ = Kopf sitzt im Fahrzeug). */
	public float seatY() {
		return switch (shape) {
			case TRUCK -> 0.0f;
			case SUV -> -0.37f;
			case SPORTS -> -0.72f;
			case CAR -> -0.40f;
		};
	}

	public float seatForward() {
		return shape == Shape.TRUCK ? length / 2f - 1.0f : -length * 0.05f + 0.2f;
	}
}
