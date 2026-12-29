package com.anton.antonstrowel.network;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.item.TrowelItem;
import com.anton.antonstrowel.registry.ModDataComponents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class ModNetworking {
	private ModNetworking() {
	}

	public record CyclePresetPayload() implements CustomPacketPayload {
		public static final Type<CyclePresetPayload> TYPE = new Type<>(AntonsTrowel.id("cycle_preset"));
		public static final StreamCodec<RegistryFriendlyByteBuf, CyclePresetPayload> STREAM_CODEC =
			StreamCodec.unit(new CyclePresetPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ToggleReplacePayload() implements CustomPacketPayload {
		public static final Type<ToggleReplacePayload> TYPE = new Type<>(AntonsTrowel.id("toggle_replace"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ToggleReplacePayload> STREAM_CODEC =
			StreamCodec.unit(new ToggleReplacePayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static void register() {
		// 1.21.1-regel: Registrera alltid PayloadTypeRegistry FÖRE ServerPlayNetworking receiver
		PayloadTypeRegistry.playC2S().register(CyclePresetPayload.TYPE, CyclePresetPayload.STREAM_CODEC);
		PayloadTypeRegistry.playC2S().register(ToggleReplacePayload.TYPE, ToggleReplacePayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(CyclePresetPayload.TYPE, (payload, context) ->
			context.server().execute(() -> handleCyclePreset(context.player()))
		);

		ServerPlayNetworking.registerGlobalReceiver(ToggleReplacePayload.TYPE, (payload, context) ->
			context.server().execute(() -> handleToggleReplace(context.player()))
		);
	}

	private static void handleCyclePreset(ServerPlayer player) {
		ItemStack trowelStack = findHeldTrowel(player);
		if (trowelStack.isEmpty()) {
			return;
		}

		TrowelConfig current = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		TrowelConfig updated = current.withNextPreset();
		trowelStack.set(ModDataComponents.TROWEL_CONFIG, updated);

		Component presetName = Component.translatable(updated.preset().translationKey());
		if (updated.preset().usesHeightBounds()) {
			if (updated.hasHeightBounds()) {
				player.displayClientMessage(
					Component.translatable("message.antons_trowel.preset_selected_height", presetName, updated.yMin(), updated.yMax()),
					true
				);
			} else {
				player.displayClientMessage(
					Component.translatable("message.antons_trowel.preset_selected_no_height", presetName),
					true
				);
			}
		} else {
			player.displayClientMessage(
				Component.translatable("message.antons_trowel.preset_selected", presetName),
				true
			);
		}
	}

	private static void handleToggleReplace(ServerPlayer player) {
		ItemStack trowelStack = findHeldTrowel(player);
		if (trowelStack.isEmpty()) {
			return;
		}

		TrowelConfig current = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		TrowelConfig updated = current.withToggledReplaceMode();
		trowelStack.set(ModDataComponents.TROWEL_CONFIG, updated);

		String key = updated.replaceMode()
			? "message.antons_trowel.replace_on"
			: "message.antons_trowel.replace_off";
		player.displayClientMessage(Component.translatable(key), true);
	}

	private static ItemStack findHeldTrowel(ServerPlayer player) {
		ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (main.getItem() instanceof TrowelItem) {
			return main;
		}
		ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
		if (off.getItem() instanceof TrowelItem) {
			return off;
		}
		return ItemStack.EMPTY;
	}
}
