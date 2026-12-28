package com.anton.antonstrowel.config;

import net.minecraft.util.StringRepresentable;

public enum TrowelPreset implements StringRepresentable {
	RANDOM("random", 0.0, 0.0, 0.0, false),
	WALL("wall", 4.5, 0.35, 0.06, true),
	PATH("path", 3.5, 0.35, 0.08, false),
	ROOF("roof", 4.0, 0.45, 0.04, true);

	private final String serializedName;
	private final double noiseScale;
	private final double noiseStrength;
	private final double dither;
	private final boolean usesHeightBounds;

	TrowelPreset(String serializedName, double noiseScale, double noiseStrength, double dither, boolean usesHeightBounds) {
		this.serializedName = serializedName;
		this.noiseScale = noiseScale;
		this.noiseStrength = noiseStrength;
		this.dither = dither;
		this.usesHeightBounds = usesHeightBounds;
	}

	@Override
	public String getSerializedName() {
		return this.serializedName;
	}

	public double noiseScale() {
		return this.noiseScale;
	}

	public double noiseStrength() {
		return this.noiseStrength;
	}

	public double dither() {
		return this.dither;
	}

	public boolean usesHeightBounds() {
		return this.usesHeightBounds;
	}

	public String translationKey() {
		return "preset.antons_trowel." + this.serializedName;
	}

	public TrowelPreset next() {
		TrowelPreset[] values = values();
		return values[(this.ordinal() + 1) % values.length];
	}
}
