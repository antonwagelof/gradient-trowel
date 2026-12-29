package com.anton.antonstrowel.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public record TrowelConfig(
	TrowelPreset preset,
	int yMin,
	int yMax,
	boolean expectingTop,
	int seed,
	boolean replaceMode,
	Optional<GlobalPos> linkedChest
) {
	public static final TrowelConfig DEFAULT = new TrowelConfig(
		TrowelPreset.RANDOM, 0, 0, false, 1337, false, Optional.empty()
	);

	public static final Codec<TrowelConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		StringRepresentable.fromEnum(TrowelPreset::values).fieldOf("preset").forGetter(TrowelConfig::preset),
		Codec.INT.fieldOf("y_min").forGetter(TrowelConfig::yMin),
		Codec.INT.fieldOf("y_max").forGetter(TrowelConfig::yMax),
		Codec.BOOL.fieldOf("expecting_top").forGetter(TrowelConfig::expectingTop),
		Codec.INT.fieldOf("seed").forGetter(TrowelConfig::seed),
		Codec.BOOL.optionalFieldOf("replace_mode", false).forGetter(TrowelConfig::replaceMode),
		GlobalPos.CODEC.optionalFieldOf("linked_chest").forGetter(TrowelConfig::linkedChest)
	).apply(instance, TrowelConfig::new));

	private static final StreamCodec<ByteBuf, Optional<GlobalPos>> OPTIONAL_GLOBAL_POS_CODEC =
		ByteBufCodecs.optional(GlobalPos.STREAM_CODEC);

	public static final StreamCodec<ByteBuf, TrowelConfig> STREAM_CODEC = StreamCodec.of(
		TrowelConfig::encode,
		TrowelConfig::decode
	);

	private static void encode(ByteBuf buf, TrowelConfig config) {
		ByteBufCodecs.VAR_INT.encode(buf, config.preset.ordinal());
		ByteBufCodecs.VAR_INT.encode(buf, config.yMin);
		ByteBufCodecs.VAR_INT.encode(buf, config.yMax);
		buf.writeBoolean(config.expectingTop);
		ByteBufCodecs.VAR_INT.encode(buf, config.seed);
		buf.writeBoolean(config.replaceMode);
		OPTIONAL_GLOBAL_POS_CODEC.encode(buf, config.linkedChest);
	}

	private static TrowelConfig decode(ByteBuf buf) {
		int ordinal = ByteBufCodecs.VAR_INT.decode(buf);
		TrowelPreset[] presets = TrowelPreset.values();
		TrowelPreset preset = presets[Math.floorMod(ordinal, presets.length)];
		int yMin = ByteBufCodecs.VAR_INT.decode(buf);
		int yMax = ByteBufCodecs.VAR_INT.decode(buf);
		boolean expectingTop = buf.readBoolean();
		int seed = ByteBufCodecs.VAR_INT.decode(buf);
		boolean replaceMode = buf.readBoolean();
		Optional<GlobalPos> linkedChest = OPTIONAL_GLOBAL_POS_CODEC.decode(buf);
		return new TrowelConfig(preset, yMin, yMax, expectingTop, seed, replaceMode, linkedChest);
	}

	public boolean hasHeightBounds() {
		return this.yMin != this.yMax;
	}

	public boolean isLinked() {
		return this.linkedChest.isPresent();
	}

	public TrowelConfig withNextPreset() {
		return new TrowelConfig(this.preset.next(), this.yMin, this.yMax, false, this.seed, this.replaceMode, this.linkedChest);
	}

	public TrowelConfig withToggledReplaceMode() {
		return new TrowelConfig(this.preset, this.yMin, this.yMax, this.expectingTop, this.seed, !this.replaceMode, this.linkedChest);
	}

	public TrowelConfig withMarkedY(int clickedY) {
		if (!this.expectingTop) {
			return new TrowelConfig(this.preset, clickedY, clickedY, true, this.seed, this.replaceMode, this.linkedChest);
		}
		int min = Math.min(this.yMin, clickedY);
		int max = Math.max(this.yMin, clickedY);
		return new TrowelConfig(this.preset, min, max, false, this.seed, this.replaceMode, this.linkedChest);
	}

	public TrowelConfig withLinkedChest(GlobalPos pos) {
		return new TrowelConfig(this.preset, this.yMin, this.yMax, this.expectingTop, this.seed, this.replaceMode, Optional.of(pos));
	}

	public TrowelConfig withoutLinkedChest() {
		return new TrowelConfig(this.preset, this.yMin, this.yMax, this.expectingTop, this.seed, this.replaceMode, Optional.empty());
	}
}
