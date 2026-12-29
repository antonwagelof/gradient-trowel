package com.anton.antonstrowel.client;

import com.anton.antonstrowel.item.TrowelItem;
import com.anton.antonstrowel.network.ModNetworking;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public class AntonsTrowelClient implements ClientModInitializer {
	private static KeyMapping cyclePresetKey;

	@Override
	public void onInitializeClient() {
		TrowelHudOverlay.register();

		cyclePresetKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.antons_trowel.cycle_preset",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_R,
			"category.antons_trowel"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (cyclePresetKey.consumeClick()) {
				Player player = client.player;
				if (player != null && isHoldingTrowel(player)) {
					if (Screen.hasShiftDown()) {
						ClientPlayNetworking.send(new ModNetworking.ToggleReplacePayload());
					} else {
						ClientPlayNetworking.send(new ModNetworking.CyclePresetPayload());
					}
				}
			}
		});
	}

	private static boolean isHoldingTrowel(Player player) {
		return player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof TrowelItem
			|| player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof TrowelItem;
	}
}
