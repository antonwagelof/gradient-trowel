package com.anton.antonstrowel.item;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.util.TrowelBlockSelector;
import com.anton.antonstrowel.util.TrowelLinkedStorage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class TrowelItem extends TieredItem {
	private static final float TROWEL_MINING_SPEED_MULTIPLIER = 0.60F;

	private final int linkRange;

	public TrowelItem(Tier tier, int linkRange, Properties properties) {
		super(tier, properties.component(DataComponents.TOOL, createToolProperties(tier)));
		this.linkRange = linkRange;
	}

	public int getLinkRange() {
		return this.linkRange;
	}

	private static Tool createToolProperties(Tier tier) {
		float speed = tier.getSpeed() * TROWEL_MINING_SPEED_MULTIPLIER;
		return new Tool(
			List.of(
				Tool.Rule.deniesDrops(tier.getIncorrectBlocksForDrops()),
				Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, speed),
				Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, speed),
				Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, speed)
			),
			1.0F,
			1
		);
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
		BlockPos clickedPos = context.getClickedPos();

		// 1. Shift + högerklick på Chest / Barrel / Shulker Box länkar eller avlänkar kistan
		if (player.isShiftKeyDown() && TrowelLinkedStorage.isLinkableContainer(level, clickedPos)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			GlobalPos target = GlobalPos.of(level.dimension(), clickedPos);
			if (config.linkedChest().isPresent() && config.linkedChest().get().equals(target)) {
				trowelStack.set(ModDataComponents.TROWEL_CONFIG, config.withoutLinkedChest());
				level.playSound(null, clickedPos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.7F, 1.0F);
				player.displayClientMessage(Component.translatable("message.antons_trowel.unlinked"), true);
			} else {
				trowelStack.set(ModDataComponents.TROWEL_CONFIG, config.withLinkedChest(target));
				level.playSound(null, clickedPos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.BLOCKS, 1.0F, 1.0F);
				player.displayClientMessage(
					Component.translatable(
						"message.antons_trowel.linked",
						clickedPos.getX(), clickedPos.getY(), clickedPos.getZ(), this.linkRange
					),
					true
				);
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Shift + högerklick på vanligt block markerar botten (Y_min) och topp (Y_max) i Vägg-läget
		if (player.isShiftKeyDown() && config.preset().usesHeightBounds()) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			int clickedY = clickedPos.getY();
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

		BlockPos targetPos = clickedPos.relative(context.getClickedFace());
		BlockHitResult hitResult = new BlockHitResult(
			context.getClickLocation(),
			context.getClickedFace(),
			clickedPos,
			context.isInside()
		);

		// 3. Om troweln är länkad: använd ENDAST den länkade kistans översta rad + buffer
		if (config.isLinked()) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			TrowelLinkedStorage.LinkedAccess access = TrowelLinkedStorage.resolve(
				level, player, trowelStack, config, targetPos, this.linkRange
			);
			if (access == null) {
				return InteractionResult.FAIL;
			}

			ItemStack chosenPaletteStack = TrowelBlockSelector.selectStack(level, targetPos, access.palette(), config);
			if (!(chosenPaletteStack.getItem() instanceof BlockItem blockItem)) {
				return InteractionResult.PASS;
			}

			boolean placed = TrowelLinkedStorage.extractAndRun(
				level,
				player,
				access.container(),
				chosenPaletteStack,
				() -> {
					// Skicka en kopia med count=1 till BlockItem#place så den inte rör kistan direkt
					ItemStack placementCopy = chosenPaletteStack.copyWithCount(1);
					BlockPlaceContext placeContext = new BlockPlaceContext(player, context.getHand(), placementCopy, hitResult);
					return blockItem.place(placeContext).consumesAction();
				}
			);

			if (placed) {
				if (!player.hasInfiniteMaterials()) {
					trowelStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
				}
				return InteractionResult.CONSUME;
			}
			return InteractionResult.FAIL;
		}

		// 4. Olänkad trowel: använd hotbaren (slot 0–8) precis som tidigare
		List<ItemStack> candidates = collectHotbarBlockStacks(player.getInventory());
		if (candidates.isEmpty()) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		ItemStack chosenStack = TrowelBlockSelector.selectStack(level, targetPos, candidates, config);
		if (!(chosenStack.getItem() instanceof BlockItem blockItem)) {
			return InteractionResult.PASS;
		}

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

		Component replaceState = Component.translatable(
			config.replaceMode() ? "tooltip.antons_trowel.on" : "tooltip.antons_trowel.off"
		).withStyle(config.replaceMode() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
		tooltip.add(Component.translatable("tooltip.antons_trowel.replace_mode", replaceState).withStyle(ChatFormatting.GRAY));

		config.linkedChest().ifPresent(linked -> {
			BlockPos pos = linked.pos();
			tooltip.add(
				Component.translatable(
					"tooltip.antons_trowel.linked_chest",
					pos.getX(), pos.getY(), pos.getZ(), this.linkRange
				).withStyle(ChatFormatting.GOLD)
			);
		});

		if (config.preset().usesHeightBounds() && config.hasHeightBounds()) {
			tooltip.add(
				Component.translatable("tooltip.antons_trowel.height_range", config.yMin(), config.yMax())
					.withStyle(ChatFormatting.DARK_GRAY)
			);
		}
		tooltip.add(Component.translatable("tooltip.antons_trowel.cycle_hint").withStyle(ChatFormatting.DARK_GRAY));
	}

	public static List<ItemStack> collectHotbarBlockStacks(Inventory inventory) {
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
