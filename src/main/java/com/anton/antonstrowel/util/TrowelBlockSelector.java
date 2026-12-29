package com.anton.antonstrowel.util;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class TrowelBlockSelector {
	private TrowelBlockSelector() {
	}

	public static ItemStack selectStack(Level level, BlockPos targetPos, List<ItemStack> candidates, TrowelConfig config) {
		if (candidates.size() == 1) {
			return candidates.getFirst();
		}

		TrowelPreset preset = config.preset();
		if (preset == TrowelPreset.RANDOM) {
			return candidates.get(level.getRandom().nextInt(candidates.size()));
		}

		int yMin = config.hasHeightBounds() ? config.yMin() : targetPos.getY() - 5;
		int yMax = config.hasHeightBounds() ? config.yMax() : targetPos.getY() + 5;
		double rawHeight = clamp01((double) (targetPos.getY() - yMin) / (double) Math.max(1, yMax - yMin));
		// Mjuk kantmarginal (0.12 -> 0.88) så både botten och toppen får naturligt överlapp även med 3–4 block
		double baseT = 0.12 + rawHeight * 0.76;

		double scale = preset.noiseScale();
		double detailScale = scale * 0.36;
		// 2-lagers Noise (FBM): stora böljande sjok (65%) + små överlappsdetaljer (35%)
		double nLarge = SimplexNoise.noise3D(
			targetPos.getX() / scale,
			targetPos.getY() / scale,
			targetPos.getZ() / scale,
			config.seed()
		);
		double nDetail = SimplexNoise.noise3D(
			targetPos.getX() / detailScale,
			targetPos.getY() / detailScale,
			targetPos.getZ() / detailScale,
			config.seed() + 1013
		);
		double nVal = nLarge * 0.65 + nDetail * 0.35;
		double dither = (SimplexNoise.hash01(targetPos.getX(), targetPos.getY(), targetPos.getZ(), config.seed() + 7919) - 0.5)
			* preset.dither();

		double t = clamp01(baseT + (nVal - 0.5) * preset.noiseStrength() * 1.4 + dither);
		int index = Math.min(candidates.size() - 1, (int) Math.floor(t * candidates.size()));
		return candidates.get(index);
	}

	/**
	 * Väljer ersättningsblock för Ersättningsläge.
	 * Returnerar ItemStack.EMPTY om inget byte behövs (t.ex. om målblocket redan är samma blocktyp).
	 */
	public static ItemStack selectReplacementStack(
		Level level,
		BlockPos pos,
		BlockState oldState,
		List<ItemStack> candidates,
		TrowelConfig config
	) {
		if (config.preset() == TrowelPreset.RANDOM) {
			List<ItemStack> different = new ArrayList<>();
			for (ItemStack stack : candidates) {
				if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() != oldState.getBlock()) {
					different.add(stack);
				}
			}
			if (different.isEmpty()) {
				return ItemStack.EMPTY;
			}
			return different.get(level.getRandom().nextInt(different.size()));
		}

		ItemStack chosen = selectStack(level, pos, candidates, config);
		if (chosen.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == oldState.getBlock()) {
			return ItemStack.EMPTY;
		}
		return chosen;
	}

	private static double clamp01(double value) {
		return Math.max(0.0, Math.min(1.0, value));
	}
}
