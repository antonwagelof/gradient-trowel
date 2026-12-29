package com.anton.antonstrowel.client;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import com.anton.antonstrowel.item.TrowelItem;
import com.anton.antonstrowel.registry.ModDataComponents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TrowelHudOverlay {
	private static final int PILL_BG_COLOR = 0x88101216;
	private static final int PADDING_X = 6;
	private static final int PADDING_Y = 2;

	private TrowelHudOverlay() {
	}

	public static void register() {
		HudRenderCallback.EVENT.register(TrowelHudOverlay::render);
	}

	private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null || client.level == null || client.options.hideGui) {
			return;
		}

		ItemStack trowelStack = findHeldTrowel(player);
		if (trowelStack.isEmpty() || !(trowelStack.getItem() instanceof TrowelItem trowelItem)) {
			return;
		}

		TrowelConfig config = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		Component line = buildStatusLine(player, trowelItem, config);

		Font font = client.font;
		int textWidth = font.width(line);
		int x = (graphics.guiWidth() - textWidth) / 2;
		int y = player.isCreative() ? graphics.guiHeight() - 36 : graphics.guiHeight() - 52;

		graphics.fill(
			x - PADDING_X,
			y - PADDING_Y,
			x + textWidth + PADDING_X,
			y + font.lineHeight + PADDING_Y - 1,
			PILL_BG_COLOR
		);
		graphics.drawString(font, line, x, y, 0xFFFFFF, true);
	}

	private static Component buildStatusLine(Player player, TrowelItem trowelItem, TrowelConfig config) {
		MutableComponent line = Component.empty();
		Component separator = Component.literal("  |  ").withStyle(ChatFormatting.DARK_GRAY);

		// 1. Läge (Slump / Vägg)
		ChatFormatting modeColor = config.preset() == TrowelPreset.WALL ? ChatFormatting.AQUA : ChatFormatting.WHITE;
		line.append(Component.translatable(config.preset().translationKey()).withStyle(modeColor));

		// 2. Höjdgradient i Vägg-läget
		if (config.preset().usesHeightBounds()) {
			line.append(separator);
			if (config.expectingTop()) {
				line.append(Component.translatable("hud.antons_trowel.height_pending", config.yMin())
					.withStyle(ChatFormatting.YELLOW));
			} else if (config.hasHeightBounds()) {
				line.append(Component.translatable("hud.antons_trowel.height_range", config.yMin(), config.yMax())
					.withStyle(ChatFormatting.GRAY));
			} else {
				line.append(Component.translatable("hud.antons_trowel.height_unset")
					.withStyle(ChatFormatting.YELLOW));
			}
		}

		// 3. Ersättningsläge (visas tydligt i grönt när det är PÅ)
		if (config.replaceMode()) {
			line.append(separator);
			line.append(Component.translatable("hud.antons_trowel.replace_on").withStyle(ChatFormatting.GREEN));
		}

		// 4. Länkad kista + live-avstånd (rött om utanför räckvidd)
		if (config.linkedChest().isPresent()) {
			GlobalPos linked = config.linkedChest().get();
			line.append(separator);
			if (!player.level().dimension().equals(linked.dimension())) {
				line.append(Component.translatable("hud.antons_trowel.linked_other_dim").withStyle(ChatFormatting.RED));
			} else {
				int dist = (int) Math.round(Math.sqrt(linked.pos().distSqr(player.blockPosition())));
				int maxRange = trowelItem.getLinkRange();
				boolean inRange = dist <= maxRange;
				line.append(
					Component.translatable("hud.antons_trowel.linked_distance", dist, maxRange)
						.withStyle(inRange ? ChatFormatting.GOLD : ChatFormatting.RED)
				);
			}
		}

		return line;
	}

	private static ItemStack findHeldTrowel(Player player) {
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
