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

	public static void register() {
		// 1.21.1-regel: Registrera alltid PayloadTypeRegistry FÖRE ServerPlayNetworking receiver
		PayloadTypeRegistry.playC2S().register(CyclePresetPayload.TYPE, CyclePresetPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(CyclePresetPayload.TYPE, (payload, context) ->
			context.server().execute(() -> handleCyclePreset(context.player()))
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
		player.displayClientMessage(
			Component.translatable("message.antons_trowel.preset_selected", presetName),
			true
		);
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
