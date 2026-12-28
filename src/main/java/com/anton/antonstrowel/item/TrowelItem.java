package com.anton.antonstrowel.item;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.util.TrowelBlockSelector;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class TrowelItem extends TieredItem {
	public TrowelItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}

		ItemStack trowelStack = context.getItemInHand();
		TrowelConfig config = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		Level level = context.getLevel();

		// Shift + högerklick markerar botten (Y_min) och topp (Y_max) för Borgmur & Tak
		if (player.isShiftKeyDown() && config.preset().usesHeightBounds()) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			int clickedY = context.getClickedPos().getY();
			TrowelConfig updated = config.withMarkedY(clickedY);
			trowelStack.set(ModDataComponents.TROWEL_CONFIG, updated);

			if (updated.expectingTop()) {
				player.displayClientMessage(
					Component.translatable("message.antons_trowel.marked_bottom", clickedY),
					true
				);
			} else {
				player.displayClientMessage(
					Component.translatable("message.antons_trowel.marked_range", updated.yMin(), updated.yMax()),
					true
				);
			}
			return InteractionResult.SUCCESS;
		}

		List<ItemStack> candidates = collectHotbarBlockStacks(player.getInventory());
		if (candidates.isEmpty()) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace());
		ItemStack chosenStack = TrowelBlockSelector.selectStack(level, targetPos, candidates, config);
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

		InteractionResult result = blockItem.place(placeContext);
		if (result.consumesAction() && !player.hasInfiniteMaterials()) {
			trowelStack.hurtAndBreak(
				1,
				player,
				LivingEntity.getSlotForHand(context.getHand())
			);
		}
		return result;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		TrowelConfig config = stack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		Component presetName = Component.translatable(config.preset().translationKey()).withStyle(ChatFormatting.AQUA);
		tooltip.add(Component.translatable("tooltip.antons_trowel.preset", presetName).withStyle(ChatFormatting.GRAY));

		if (config.preset().usesHeightBounds() && config.hasHeightBounds()) {
			tooltip.add(
				Component.translatable("tooltip.antons_trowel.height_range", config.yMin(), config.yMax())
					.withStyle(ChatFormatting.DARK_GRAY)
			);
		}
		tooltip.add(Component.translatable("tooltip.antons_trowel.cycle_hint").withStyle(ChatFormatting.DARK_GRAY));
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
