package com.anton.antonstrowel.client;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import com.anton.antonstrowel.item.TrowelItem;
import com.anton.antonstrowel.registry.ModDataComponents;
import java.util.Objects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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

/**
 * Visar trowel-status i äkta Vanilla-stil: ren skuggad text precis ovanför
 * item-namnet som bara dyker upp när du byter slot eller ändrar inställning
 * och sedan tonar bort på exakt samma timer (40 ticks) som Vanilla.
 */
public final class TrowelHudOverlay {
	private static final int VANILLA_HIGHLIGHT_TICKS = 40;

	private static int highlightTimer = 0;
	private static int lastSelectedSlot = -1;
	private static ItemStack lastTrowelStack = ItemStack.EMPTY;
	private static TrowelConfig lastConfig = null;

	private TrowelHudOverlay() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(TrowelHudOverlay::tick);
		HudRenderCallback.EVENT.register(TrowelHudOverlay::render);
	}

	private static void tick(Minecraft client) {
		Player player = client.player;
		if (player == null) {
			reset();
			return;
		}

		ItemStack held = findHeldTrowel(player);
		//? if >=1.21.5 {
		/*int currentSlot = player.getInventory().getSelectedSlot();
		*///?} else {
		int currentSlot = player.getInventory().selected;
		//?}

		if (held.isEmpty()) {
			reset();
			lastSelectedSlot = currentSlot;
			return;
		}

		TrowelConfig currentConfig = held.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		boolean slotChanged = currentSlot != lastSelectedSlot;
		boolean itemChanged = !ItemStack.isSameItem(held, lastTrowelStack);
		boolean configChanged = !Objects.equals(currentConfig, lastConfig);

		if (slotChanged || itemChanged || configChanged) {
			highlightTimer = VANILLA_HIGHLIGHT_TICKS;
			lastSelectedSlot = currentSlot;
			lastTrowelStack = held.copy();
			lastConfig = currentConfig;
		} else if (highlightTimer > 0) {
			highlightTimer--;
		}
	}

	private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		if (highlightTimer <= 0) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null || client.level == null || client.options.hideGui) {
			return;
		}

		ItemStack trowelStack = findHeldTrowel(player);
		if (trowelStack.isEmpty() || !(trowelStack.getItem() instanceof TrowelItem trowelItem)) {
			return;
		}

		// Exakt samma alpha fade-out som Vanilla:s Gui#renderSelectedItemName
		int alpha = (int) ((float) highlightTimer * 256.0F / 10.0F);
		if (alpha > 255) {
			alpha = 255;
		}
		if (alpha <= 8) {
			return;
		}

		TrowelConfig config = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		Component line = buildCompactLine(player, trowelItem, config);

		Font font = client.font;
		int textWidth = font.width(line);
		int x = (graphics.guiWidth() - textWidth) / 2;

		// Precis ovanför Vanilla:s item-namn (59 i Survival, 45 i Creative)
		int itemNameY = graphics.guiHeight() - 59;
		if (client.gameMode != null && !client.gameMode.canHurtPlayer()) {
			itemNameY += 14;
		}
		int y = itemNameY - 11;

		int color = 0xFFFFFF | (alpha << 24);
		graphics.drawString(font, line, x, y, color, true);
	}

	private static Component buildCompactLine(Player player, TrowelItem trowelItem, TrowelConfig config) {
		MutableComponent line = Component.empty();
		Component separator = Component.literal(" • ").withStyle(ChatFormatting.GRAY);

		String shortModeKey = config.preset() == TrowelPreset.WALL
			? "hud.antons_trowel.mode_wall"
			: "hud.antons_trowel.mode_random";
		line.append(Component.translatable(shortModeKey).withStyle(ChatFormatting.WHITE));

		if (config.preset().usesHeightBounds()) {
			line.append(separator);
			if (config.expectingTop()) {
				line.append(Component.translatable("hud.antons_trowel.height_pending", config.yMin())
					.withStyle(ChatFormatting.YELLOW));
			} else if (config.hasHeightBounds()) {
				line.append(Component.translatable("hud.antons_trowel.height_range", config.yMin(), config.yMax())
					.withStyle(ChatFormatting.WHITE));
			} else {
				line.append(Component.translatable("hud.antons_trowel.height_unset")
					.withStyle(ChatFormatting.YELLOW));
			}
		}

		if (config.replaceMode()) {
			line.append(separator);
			line.append(Component.translatable("hud.antons_trowel.replace_on").withStyle(ChatFormatting.WHITE));
		}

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
						.withStyle(inRange ? ChatFormatting.WHITE : ChatFormatting.RED)
				);
			}
		}

		return line;
	}

	private static void reset() {
		highlightTimer = 0;
		lastTrowelStack = ItemStack.EMPTY;
		lastConfig = null;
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
