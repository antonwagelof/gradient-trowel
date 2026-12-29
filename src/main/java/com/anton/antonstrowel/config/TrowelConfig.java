package com.anton.antonstrowel.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public record TrowelConfig(
	TrowelPreset preset,
	int yMin,
	int yMax,
	boolean expectingTop,
	int seed,
	boolean replaceMode
) {
	public static final TrowelConfig DEFAULT = new TrowelConfig(TrowelPreset.RANDOM, 0, 0, false, 1337, false);

	public static final Codec<TrowelConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		StringRepresentable.fromEnum(TrowelPreset::values).fieldOf("preset").forGetter(TrowelConfig::preset),
		Codec.INT.fieldOf("y_min").forGetter(TrowelConfig::yMin),
		Codec.INT.fieldOf("y_max").forGetter(TrowelConfig::yMax),
		Codec.BOOL.fieldOf("expecting_top").forGetter(TrowelConfig::expectingTop),
		Codec.INT.fieldOf("seed").forGetter(TrowelConfig::seed),
		Codec.BOOL.optionalFieldOf("replace_mode", false).forGetter(TrowelConfig::replaceMode)
	).apply(instance, TrowelConfig::new));

	public static final StreamCodec<ByteBuf, TrowelConfig> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT.map(i -> TrowelPreset.values()[Math.floorMod(i, TrowelPreset.values().length)], Enum::ordinal),
		TrowelConfig::preset,
		ByteBufCodecs.VAR_INT,
		TrowelConfig::yMin,
		ByteBufCodecs.VAR_INT,
		TrowelConfig::yMax,
		ByteBufCodecs.BOOL,
		TrowelConfig::expectingTop,
		ByteBufCodecs.VAR_INT,
		TrowelConfig::seed,
		ByteBufCodecs.BOOL,
		TrowelConfig::replaceMode,
		TrowelConfig::new
	);

	public boolean hasHeightBounds() {
		return this.yMin != this.yMax;
	}

	public TrowelConfig withNextPreset() {
		return new TrowelConfig(this.preset.next(), this.yMin, this.yMax, false, this.seed, this.replaceMode);
	}

	public TrowelConfig withToggledReplaceMode() {
		return new TrowelConfig(this.preset, this.yMin, this.yMax, this.expectingTop, this.seed, !this.replaceMode);
	}

	public TrowelConfig withMarkedY(int clickedY) {
		if (!this.expectingTop) {
			return new TrowelConfig(this.preset, clickedY, clickedY, true, this.seed, this.replaceMode);
		}
		int min = Math.min(this.yMin, clickedY);
		int max = Math.max(this.yMin, clickedY);
		return new TrowelConfig(this.preset, min, max, false, this.seed, this.replaceMode);
	}
}
