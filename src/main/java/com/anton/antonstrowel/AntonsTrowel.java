package com.anton.antonstrowel;

import com.anton.antonstrowel.event.TrowelReplaceHandler;
import com.anton.antonstrowel.network.ModNetworking;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.registry.ModItems;
import net.fabricmc.api.ModInitializer;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AntonsTrowel implements ModInitializer {
	public static final String MOD_ID = "antons_trowel";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModDataComponents.register();
		ModItems.register();
		ModNetworking.register();
		TrowelReplaceHandler.register();
		LOGGER.info("Anton's Trowel initialized!");
	}

	//? if >=1.21.11 {
	/*public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
	*///?} else {
	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
	//?}
}
