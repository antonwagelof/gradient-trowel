package com.anton.antonstrowel.gametest;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.registry.ModItems;
import com.anton.antonstrowel.util.TrowelBlockSelector;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TrowelGameTests implements FabricGameTest {

	@GameTest(template = EMPTY_STRUCTURE)
	public void survivalPlacementConsumesBlockAndDurability(GameTestHelper helper) {
		BlockPos baseRel = new BlockPos(1, 1, 1);
		BlockPos placedRel = new BlockPos(1, 2, 1);
		helper.setBlock(baseRel, Blocks.STONE);

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.IRON_TROWEL);
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);
		player.getInventory().setItem(1, new ItemStack(Items.COBBLESTONE, 10));
		player.getInventory().setItem(2, new ItemStack(Items.OAK_PLANKS, 10));

		BlockPos baseAbs = helper.absolutePos(baseRel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(baseAbs), Direction.UP, baseAbs, false);
		InteractionResult result = trowel.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

		helper.assertTrue(result.consumesAction(), "Expected Trowel useOn to succeed in Survival");

		Block placedBlock = helper.getBlockState(placedRel).getBlock();
		helper.assertTrue(
			placedBlock == Blocks.COBBLESTONE || placedBlock == Blocks.OAK_PLANKS,
			"Expected Cobblestone or Oak Planks at placed pos, found: " + placedBlock
		);

		int remainingBlocks = player.getInventory().getItem(1).getCount()
			+ player.getInventory().getItem(2).getCount();
		helper.assertValueEqual(remainingBlocks, 19, "remaining hotbar block count");
		helper.assertValueEqual(trowel.getDamageValue(), 1, "iron trowel damage after 1 placement");

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void creativePlacementDoesNotConsumeBlockOrDurability(GameTestHelper helper) {
		BlockPos baseRel = new BlockPos(1, 1, 1);
		BlockPos placedRel = new BlockPos(1, 2, 1);
		helper.setBlock(baseRel, Blocks.STONE);

		Player player = helper.makeMockPlayer(GameType.CREATIVE);
		player.getAbilities().instabuild = true;
		ItemStack trowel = new ItemStack(ModItems.DIAMOND_TROWEL);
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);
		player.getInventory().setItem(1, new ItemStack(Items.STONE_BRICKS, 10));

		BlockPos baseAbs = helper.absolutePos(baseRel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(baseAbs), Direction.UP, baseAbs, false);
		InteractionResult result = trowel.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

		helper.assertTrue(result.consumesAction(), "Expected Trowel useOn to succeed in Creative");
		helper.assertBlockPresent(Blocks.STONE_BRICKS, placedRel);
		helper.assertValueEqual(player.getInventory().getItem(1).getCount(), 10, "creative block count unchanged");
		helper.assertValueEqual(trowel.getDamageValue(), 0, "creative trowel durability unchanged");

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void tierStatsDurabilityAndFireResistance(GameTestHelper helper) {
		ItemStack iron = new ItemStack(ModItems.IRON_TROWEL);
		ItemStack gold = new ItemStack(ModItems.GOLDEN_TROWEL);
		ItemStack diamond = new ItemStack(ModItems.DIAMOND_TROWEL);
		ItemStack netherite = new ItemStack(ModItems.NETHERITE_TROWEL);

		helper.assertValueEqual(iron.getMaxDamage(), 250, "iron max durability");
		helper.assertValueEqual(gold.getMaxDamage(), 32, "golden max durability");
		helper.assertValueEqual(diamond.getMaxDamage(), 1561, "diamond max durability");
		helper.assertValueEqual(netherite.getMaxDamage(), 2031, "netherite max durability");

		helper.assertFalse(iron.has(DataComponents.FIRE_RESISTANT), "iron should not be fire resistant");
		helper.assertTrue(netherite.has(DataComponents.FIRE_RESISTANT), "netherite must be fire resistant");

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void anvilRepairAndEnchantmentSupport(GameTestHelper helper) {
		ItemStack iron = new ItemStack(ModItems.IRON_TROWEL);
		ItemStack gold = new ItemStack(ModItems.GOLDEN_TROWEL);
		ItemStack diamond = new ItemStack(ModItems.DIAMOND_TROWEL);
		ItemStack netherite = new ItemStack(ModItems.NETHERITE_TROWEL);

		helper.assertTrue(ModItems.IRON_TROWEL.isValidRepairItem(iron, new ItemStack(Items.IRON_INGOT)), "iron repair");
		helper.assertFalse(ModItems.IRON_TROWEL.isValidRepairItem(iron, new ItemStack(Items.DIAMOND)), "iron rejects diamond");
		helper.assertTrue(ModItems.GOLDEN_TROWEL.isValidRepairItem(gold, new ItemStack(Items.GOLD_INGOT)), "gold repair");
		helper.assertTrue(ModItems.DIAMOND_TROWEL.isValidRepairItem(diamond, new ItemStack(Items.DIAMOND)), "diamond repair");
		helper.assertTrue(ModItems.NETHERITE_TROWEL.isValidRepairItem(netherite, new ItemStack(Items.NETHERITE_INGOT)), "netherite repair");

		Registry<Enchantment> enchants = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
		Holder.Reference<Enchantment> unbreaking = enchants.getHolderOrThrow(Enchantments.UNBREAKING);
		Holder.Reference<Enchantment> mending = enchants.getHolderOrThrow(Enchantments.MENDING);

		for (ItemStack stack : new ItemStack[] { iron, gold, diamond, netherite }) {
			helper.assertTrue(unbreaking.value().canEnchant(stack), stack + " should support Unbreaking");
			helper.assertTrue(mending.value().canEnchant(stack), stack + " should support Mending");
		}

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void allCraftingAndSmithingRecipesLoaded(GameTestHelper helper) {
		assertRecipeResult(helper, AntonsTrowel.id("iron_trowel"), ModItems.IRON_TROWEL);
		assertRecipeResult(helper, AntonsTrowel.id("golden_trowel"), ModItems.GOLDEN_TROWEL);
		assertRecipeResult(helper, AntonsTrowel.id("diamond_trowel"), ModItems.DIAMOND_TROWEL);
		assertRecipeResult(helper, AntonsTrowel.id("netherite_trowel_smithing"), ModItems.NETHERITE_TROWEL);

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void wallPresetRespectsHeightGradient(GameTestHelper helper) {
		List<ItemStack> palette = List.of(
			new ItemStack(Items.DEEPSLATE_BRICKS),
			new ItemStack(Items.STONE_BRICKS),
			new ItemStack(Items.MOSSY_STONE_BRICKS)
		);
		BlockPos bottomPos = helper.absolutePos(new BlockPos(2, 1, 2));
		BlockPos topPos = helper.absolutePos(new BlockPos(2, 15, 2));
		TrowelConfig wallConfig = new TrowelConfig(TrowelPreset.WALL, bottomPos.getY(), topPos.getY(), false, 1337);

		ItemStack bottomPick = TrowelBlockSelector.selectStack(helper.getLevel(), bottomPos, palette, wallConfig);
		ItemStack topPick = TrowelBlockSelector.selectStack(helper.getLevel(), topPos, palette, wallConfig);

		helper.assertTrue(
			bottomPick.is(Items.DEEPSLATE_BRICKS),
			"Expected Deepslate Bricks at bottom of wall gradient, got: " + bottomPick
		);
		helper.assertTrue(
			topPick.is(Items.MOSSY_STONE_BRICKS),
			"Expected Mossy Stone Bricks at top of wall gradient, got: " + topPick
		);

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void pathPresetDetectsGrassEdgeAndCenter(GameTestHelper helper) {
		// Bygg en liten gräskant runt z = 0 och testa mitten (långt från gräs) vs kanten (precis intill gräs)
		for (int x = 0; x <= 6; x++) {
			helper.setBlock(new BlockPos(x, 1, 0), Blocks.GRASS_BLOCK);
		}
		List<ItemStack> palette = List.of(
			new ItemStack(Items.DIRT_PATH),
			new ItemStack(Items.COARSE_DIRT),
			new ItemStack(Items.MOSS_BLOCK)
		);
		TrowelConfig pathConfig = new TrowelConfig(TrowelPreset.PATH, 0, 0, false, 1337);

		BlockPos edgePos = helper.absolutePos(new BlockPos(3, 1, 1));   // 1 block från gräs -> edgeT = 1.0
		BlockPos centerPos = helper.absolutePos(new BlockPos(3, 1, 5)); // 5 block från gräs -> edgeT = 0.0

		ItemStack edgePick = TrowelBlockSelector.selectStack(helper.getLevel(), edgePos, palette, pathConfig);
		ItemStack centerPick = TrowelBlockSelector.selectStack(helper.getLevel(), centerPos, palette, pathConfig);

		helper.assertTrue(
			edgePick.is(Items.MOSS_BLOCK),
			"Expected outer edge block (Moss) next to grass, got: " + edgePick
		);
		helper.assertTrue(
			centerPick.is(Items.DIRT_PATH),
			"Expected center path block (Dirt Path) far from grass, got: " + centerPick
		);

		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void configDataComponentPersistsPresetCycle(GameTestHelper helper) {
		ItemStack trowel = new ItemStack(ModItems.DIAMOND_TROWEL);
		TrowelConfig cfg = trowel.getOrDefault(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT);
		helper.assertTrue(cfg.preset() == TrowelPreset.RANDOM, "Default preset must be RANDOM");

		cfg = cfg.withNextPreset();
		trowel.set(ModDataComponents.TROWEL_CONFIG, cfg);
		helper.assertTrue(
			trowel.get(ModDataComponents.TROWEL_CONFIG).preset() == TrowelPreset.WALL,
			"Next preset after RANDOM must be WALL"
		);

		cfg = cfg.withNextPreset().withNextPreset();
		trowel.set(ModDataComponents.TROWEL_CONFIG, cfg);
		helper.assertTrue(
			trowel.get(ModDataComponents.TROWEL_CONFIG).preset() == TrowelPreset.ROOF,
			"Two steps after WALL must be ROOF"
		);

		helper.succeed();
	}

	private static void assertRecipeResult(GameTestHelper helper, ResourceLocation recipeId, Item expectedItem) {
		RecipeHolder<?> holder = helper.getLevel().getRecipeManager().byKey(recipeId).orElse(null);
		helper.assertTrue(holder != null, "Recipe missing: " + recipeId);
		ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
		helper.assertTrue(result.is(expectedItem), "Recipe " + recipeId + " returned unexpected item: " + result);
	}
}
