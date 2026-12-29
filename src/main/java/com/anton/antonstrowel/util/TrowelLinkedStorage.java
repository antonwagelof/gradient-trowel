package com.anton.antonstrowel.util;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Hanterar länkade kistor, barrels och Shulker Boxes:
 * - Översta raden (slot 0–8) = Palett (vänster -> höger = botten -> topp) med 1-blocks palettlås.
 * - Undre rader (slot 9+) = Buffer som förbrukas först.
 * - Utdrag sker via Fabric Transfer API inuti Transaction.openOuter().
 */
public final class TrowelLinkedStorage {
	private static final int TOP_ROW_SIZE = 9;

	private TrowelLinkedStorage() {
	}

	public record LinkedAccess(Container container, List<ItemStack> palette) {
	}

	public static boolean isLinkableContainer(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		return be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity;
	}

	@Nullable
	public static LinkedAccess resolve(
		Level level,
		Player player,
		ItemStack trowelStack,
		TrowelConfig config,
		BlockPos actionPos,
		int maxRange
	) {
		GlobalPos linked = config.linkedChest().orElse(null);
		if (linked == null) {
			return null;
		}

		if (!level.dimension().equals(linked.dimension())) {
			notifyFail(level, player, Component.translatable("message.antons_trowel.linked_wrong_dimension"));
			return null;
		}

		double distance = Math.sqrt(linked.pos().distSqr(actionPos));
		if (distance > maxRange) {
			notifyFail(
				level,
				player,
				Component.translatable("message.antons_trowel.linked_out_of_range", (int) Math.ceil(distance), maxRange)
			);
			return null;
		}

		Container container = getContainer(level, linked.pos());
		Storage<ItemVariant> sidedStorage = ItemStorage.SIDED.find(level, linked.pos(), null);
		if (container == null || sidedStorage == null) {
			// Kistan/Shulker Boxen är borttagen -> avlänka automatiskt tillbaka till hotbaren
			trowelStack.set(ModDataComponents.TROWEL_CONFIG, config.withoutLinkedChest());
			notifyFail(level, player, Component.translatable("message.antons_trowel.linked_missing_unlinked"));
			return null;
		}

		List<ItemStack> palette = collectTopRowPalette(container);
		if (palette.isEmpty()) {
			notifyFail(level, player, Component.translatable("message.antons_trowel.linked_no_palette"));
			return null;
		}

		return new LinkedAccess(container, palette);
	}

	/**
	 * Drar 1 block av vald typ (i Survival) från bufferten (slot 9+) först, annars från
	 * översta raden (slot 0–8) men aldrig sista blocket (palettlås!).
	 * Committar bara transaktionen om action.getAsBoolean() returnerar true.
	 */
	public static boolean extractAndRun(
		Level level,
		Player player,
		Container container,
		ItemStack chosenPaletteStack,
		BooleanSupplier action
	) {
		if (player.hasInfiniteMaterials()) {
			return action.getAsBoolean();
		}

		ItemVariant variant = ItemVariant.of(chosenPaletteStack);
		InventoryStorage storage = InventoryStorage.of(container, null);
		int slotCount = storage.getSlotCount();
		int topRowEnd = Math.min(TOP_ROW_SIZE, slotCount);

		try (Transaction tx = Transaction.openOuter()) {
			long extracted = 0;

			// 1. Försök först dra från buffer-raderna under översta raden (slot 9+)
			for (int slot = topRowEnd; slot < slotCount; slot++) {
				SingleSlotStorage<ItemVariant> slotView = storage.getSlot(slot);
				if (slotView.getResource().equals(variant) && slotView.getAmount() > 0) {
					extracted = slotView.extract(variant, 1, tx);
					if (extracted == 1) {
						break;
					}
				}
			}

			// 2. Om bufferten var tom: dra från översta raden MEN lämna alltid minst 1 block (palettlås)
			if (extracted == 0) {
				for (int slot = 0; slot < topRowEnd; slot++) {
					SingleSlotStorage<ItemVariant> slotView = storage.getSlot(slot);
					if (slotView.getResource().equals(variant) && slotView.getAmount() > 1) {
						extracted = slotView.extract(variant, 1, tx);
						if (extracted == 1) {
							break;
						}
					}
				}
			}

			if (extracted == 0) {
				notifyFail(
					level,
					player,
					Component.translatable("message.antons_trowel.linked_out_of_block", chosenPaletteStack.getHoverName())
				);
				return false;
			}

			if (action.getAsBoolean()) {
				tx.commit();
				return true;
			}
			return false;
		}
	}

	@Nullable
	private static Container getContainer(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof ChestBlock chestBlock) {
			return ChestBlock.getContainer(chestBlock, state, level, pos, true);
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity) {
			return (Container) be;
		}
		return null;
	}

	private static List<ItemStack> collectTopRowPalette(Container container) {
		List<ItemStack> palette = new ArrayList<>();
		int limit = Math.min(TOP_ROW_SIZE, container.getContainerSize());
		for (int slot = 0; slot < limit; slot++) {
			ItemStack stack = container.getItem(slot);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				palette.add(stack.copyWithCount(1));
			}
		}
		return palette;
	}

	private static void notifyFail(Level level, Player player, Component message) {
		player.displayClientMessage(message.copy().withStyle(ChatFormatting.WHITE), true);
		level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.5F, 1.2F);
	}
}
