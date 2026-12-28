package com.anton.antonstrowel.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class TrowelItem extends Item {
	public TrowelItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}

		List<ItemStack> candidates = collectHotbarBlockStacks(player.getInventory());
		if (candidates.isEmpty()) {
			return InteractionResult.PASS;
		}

		Level level = context.getLevel();
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		ItemStack chosenStack = candidates.get(level.getRandom().nextInt(candidates.size()));
		if (!(chosenStack.getItem() instanceof BlockItem blockItem)) {
			return InteractionResult.PASS;
		}

		BlockHitResult hitResult = new BlockHitResult(
			context.getClickLocation(),
			context.getClickedFace(),
			context.getClickedPos(),
			context.isInside()
		);
		BlockPlaceContext placeContext = new BlockPlaceContext(
			player,
			context.getHand(),
			chosenStack,
			hitResult
		);

		return blockItem.place(placeContext);
	}

	private static List<ItemStack> collectHotbarBlockStacks(Inventory inventory) {
		List<ItemStack> result = new ArrayList<>();
		int hotbarSize = Inventory.getSelectionSize(); // Slot 0–8
		for (int slot = 0; slot < hotbarSize; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				result.add(stack);
			}
		}
		return result;
	}
}
