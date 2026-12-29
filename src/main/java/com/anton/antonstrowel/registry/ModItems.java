package com.anton.antonstrowel.registry;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.item.TrowelItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.2 {
/*import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ToolMaterial;
*///?} else {
import net.minecraft.world.item.Tiers;
//?}
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
	//? if >=1.21.2 {
	/*public static final Item IRON_TROWEL = registerItem(
		"iron_trowel",
		props -> new TrowelItem(ToolMaterial.IRON, 16, props),
		new Item.Properties()
	);

	public static final Item GOLDEN_TROWEL = registerItem(
		"golden_trowel",
		props -> new TrowelItem(ToolMaterial.GOLD, 24, props),
		new Item.Properties()
	);

	public static final Item DIAMOND_TROWEL = registerItem(
		"diamond_trowel",
		props -> new TrowelItem(ToolMaterial.DIAMOND, 48, props),
		new Item.Properties()
	);

	public static final Item NETHERITE_TROWEL = registerItem(
		"netherite_trowel",
		props -> new TrowelItem(ToolMaterial.NETHERITE, 96, props),
		new Item.Properties().fireResistant()
	);
	*///?} else {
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
	//?}

	private ModItems() {
	}

	//? if >=1.21.2 {
	/*private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, AntonsTrowel.id(name));
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
	*///?} else {
	private static Item registerItem(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, AntonsTrowel.id(name), item);
	}
	//?}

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
