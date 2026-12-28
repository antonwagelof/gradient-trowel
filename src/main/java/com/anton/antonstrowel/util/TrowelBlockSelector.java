package com.anton.antonstrowel.util;

import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class TrowelBlockSelector {
	private static final int PATH_EDGE_RADIUS = 3;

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

		double baseT;
		if (preset == TrowelPreset.PATH) {
			baseT = computePathEdgeT(level, targetPos, candidates);
		} else {
			int yMin = config.hasHeightBounds() ? config.yMin() : targetPos.getY() - 5;
			int yMax = config.hasHeightBounds() ? config.yMax() : targetPos.getY() + 5;
			baseT = clamp01((double) (targetPos.getY() - yMin) / (double) Math.max(1, yMax - yMin));
		}

		double scale = preset.noiseScale();
		double nVal = SimplexNoise.noise3D(
			targetPos.getX() / scale,
			targetPos.getY() / scale,
			targetPos.getZ() / scale,
			config.seed()
		);
		double dither = (SimplexNoise.hash01(targetPos.getX(), targetPos.getY(), targetPos.getZ(), config.seed() + 7919) - 0.5)
			* preset.dither();

		double t = clamp01(baseT + (nVal - 0.5) * preset.noiseStrength() * 1.4 + dither);
		int index = Math.min(candidates.size() - 1, (int) Math.floor(t * candidates.size()));
		return candidates.get(index);
	}

	/**
	 * Mäter avståndet till närmaste icke-palettblock (t.ex. gräs) i samma plan.
	 * 0.0 = långt från kanten (mitten av stigen), 1.0 = precis intill kanten.
	 */
	private static double computePathEdgeT(Level level, BlockPos targetPos, List<ItemStack> candidates) {
		Set<Block> paletteBlocks = new HashSet<>();
		for (ItemStack stack : candidates) {
			if (stack.getItem() instanceof BlockItem blockItem) {
				paletteBlocks.add(blockItem.getBlock());
			}
		}

		double minDist = PATH_EDGE_RADIUS + 1.0;
		for (int dx = -PATH_EDGE_RADIUS; dx <= PATH_EDGE_RADIUS; dx++) {
			for (int dz = -PATH_EDGE_RADIUS; dz <= PATH_EDGE_RADIUS; dz++) {
				if (dx == 0 && dz == 0) {
					continue;
				}
				double dist = Math.hypot(dx, dz);
				if (dist >= minDist) {
					continue;
				}
				BlockState neighbor = level.getBlockState(targetPos.offset(dx, 0, dz));
				if (!neighbor.isAir() && !neighbor.canBeReplaced() && !paletteBlocks.contains(neighbor.getBlock())) {
					minDist = dist;
				}
			}
		}

		if (minDist > PATH_EDGE_RADIUS) {
			return 0.0;
		}
		// dist = 1.0 (precis vid kanten) -> 1.0, dist = 3.0 -> 0.0
		return clamp01(1.0 - (minDist - 1.0) / (PATH_EDGE_RADIUS - 1.0));
	}

	private static double clamp01(double value) {
		return Math.max(0.0, Math.min(1.0, value));
	}
}
