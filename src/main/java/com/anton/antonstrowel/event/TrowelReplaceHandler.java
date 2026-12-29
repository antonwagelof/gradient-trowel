package com.anton.antonstrowel.event;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.item.TrowelItem;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.util.TrowelBlockSelector;
import com.anton.antonstrowel.util.TrowelLinkedStorage;
import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public final class TrowelReplaceHandler {
	private TrowelReplaceHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register(TrowelReplaceHandler::onBeforeBlockBreak);
	}

	public static boolean onBeforeBlockBreak(
		Level level,
		Player player,
		BlockPos pos,
		BlockState oldState,
		@Nullable BlockEntity blockEntity
	) {
		ItemStack trowelStack = player.getMainHandItem();
		if (!(trowelStack.getItem() instanceof TrowelItem trowelItem)) {
			return true;
		}

		TrowelConfig config = trowelStack.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		if (!config.replaceMode()) {
			return true;
		}

		if (level.isClientSide()) {
			return false;
		}

		if (isProtectedBlock(level, pos, oldState, blockEntity)) {
			player.displayClientMessage(Component.translatable("message.antons_trowel.cannot_replace"), true);
			return false;
		}

		// Länkad kista: använd enbart kistans palett + buffer via Fabric Transfer API
		if (config.isLinked()) {
			TrowelLinkedStorage.LinkedAccess access = TrowelLinkedStorage.resolve(
				level, player, trowelStack, config, pos, trowelItem.getLinkRange()
			);
			if (access == null) {
				return false;
			}

			ItemStack chosenPaletteStack = TrowelBlockSelector.selectReplacementStack(
				level, pos, oldState, access.palette(), config
			);
			if (chosenPaletteStack.isEmpty() || !(chosenPaletteStack.getItem() instanceof BlockItem blockItem)) {
				return false;
			}

			BlockState newState = copyMatchingProperties(oldState, blockItem.getBlock().defaultBlockState());
			boolean swapped = TrowelLinkedStorage.extractAndRun(
				level,
				player,
				access.container(),
				chosenPaletteStack,
				() -> {
					if (!player.hasInfiniteMaterials()) {
						Block.dropResources(oldState, level, pos, null, player, trowelStack);
					}
					applyReplacedBlock(level, pos, newState);
					return true;
				}
			);
			if (swapped && !player.hasInfiniteMaterials()) {
				trowelStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
			}
			return false;
		}

		// Olänkad trowel: använd hotbaren (slot 0–8)
		List<ItemStack> candidates = TrowelItem.collectHotbarBlockStacks(player.getInventory());
		if (candidates.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.antons_trowel.no_blocks"), true);
			return false;
		}

		ItemStack chosenStack = TrowelBlockSelector.selectReplacementStack(level, pos, oldState, candidates, config);
		if (chosenStack.isEmpty() || !(chosenStack.getItem() instanceof BlockItem blockItem)) {
			return false;
		}

		BlockState newState = copyMatchingProperties(oldState, blockItem.getBlock().defaultBlockState());

		if (!player.hasInfiniteMaterials()) {
			Block.dropResources(oldState, level, pos, null, player, trowelStack);
			chosenStack.shrink(1);
			trowelStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
		}

		applyReplacedBlock(level, pos, newState);
		return false;
	}

	private static void applyReplacedBlock(Level level, BlockPos pos, BlockState newState) {
		level.setBlock(pos, newState, Block.UPDATE_ALL);
		SoundType sound = newState.getSoundType();
		level.playSound(
			null,
			pos,
			sound.getPlaceSound(),
			SoundSource.BLOCKS,
			(sound.getVolume() + 1.0F) / 2.0F,
			sound.getPitch() * 0.8F
		);
	}

	private static boolean isProtectedBlock(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
		if (blockEntity != null) {
			return true;
		}
		if (state.getDestroySpeed(level, pos) < 0.0F) {
			return true;
		}
		Block block = state.getBlock();
		return block instanceof DoorBlock || block instanceof BedBlock || block instanceof DoublePlantBlock;
	}

	private static BlockState copyMatchingProperties(BlockState from, BlockState to) {
		BlockState result = to;
		for (Property<?> property : from.getProperties()) {
			if (result.hasProperty(property)) {
				result = copyProperty(from, result, property);
			}
		}
		return result;
	}

	private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
		return to.setValue(property, from.getValue(property));
	}
}
