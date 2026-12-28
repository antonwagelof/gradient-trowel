package com.anton.antonstrowel.registry;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.config.TrowelConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModDataComponents {
	public static final DataComponentType<TrowelConfig> TROWEL_CONFIG = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		AntonsTrowel.id("trowel_config"),
		DataComponentType.<TrowelConfig>builder()
			.persistent(TrowelConfig.CODEC)
			.networkSynchronized(TrowelConfig.STREAM_CODEC)
			.build()
	);

	private ModDataComponents() {
	}

	public static void register() {
		// Statisk initiering registrerar DataComponentType ovan
	}
}
