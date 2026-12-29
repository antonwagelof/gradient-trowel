package com.anton.antonstrowel.registry;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.item.TrowelItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

public final class ModItems {
	public static final Item IRON_TROWEL = registerItem(
		"iron_trowel",
		new TrowelItem(Tiers.IRON, 16, new Item.Properties())
	);

	public static final Item GOLDEN_TROWEL = registerItem(
		"golden_trowel",
		new TrowelItem(Tiers.GOLD, 24, new Item.Properties())
	);

	public static final Item DIAMOND_TROWEL = registerItem(
		"diamond_trowel",
		new TrowelItem(Tiers.DIAMOND, 48, new Item.Properties())
	);

	public static final Item NETHERITE_TROWEL = registerItem(
		"netherite_trowel",
		new TrowelItem(Tiers.NETHERITE, 96, new Item.Properties().fireResistant())
	);

	private ModItems() {
	}

	private static Item registerItem(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, AntonsTrowel.id(name), item);
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(entries -> {
				entries.accept(IRON_TROWEL);
				entries.accept(GOLDEN_TROWEL);
				entries.accept(DIAMOND_TROWEL);
				entries.accept(NETHERITE_TROWEL);
			});
	}
}
