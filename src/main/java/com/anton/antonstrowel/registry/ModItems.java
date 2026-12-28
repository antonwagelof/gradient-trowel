package com.anton.antonstrowel.registry;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.item.TrowelItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final Item TROWEL = Registry.register(
		BuiltInRegistries.ITEM,
		AntonsTrowel.id("trowel"),
		new TrowelItem(new Item.Properties().stacksTo(1))
	);

	private ModItems() {
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(entries -> entries.accept(TROWEL));
	}
}
