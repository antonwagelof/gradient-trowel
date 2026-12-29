package com.anton.antonstrowel.gametest;

import com.anton.antonstrowel.AntonsTrowel;
import com.anton.antonstrowel.config.TrowelConfig;
import com.anton.antonstrowel.config.TrowelPreset;
import com.anton.antonstrowel.event.TrowelReplaceHandler;
import com.anton.antonstrowel.registry.ModDataComponents;
import com.anton.antonstrowel.registry.ModItems;
import com.anton.antonstrowel.util.TrowelBlockSelector;
import java.util.List;
import java.util.Optional;
//? if >=1.21.5 {
/*import net.fabricmc.fabric.api.gametest.v1.GameTest;
*///?} else {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.2 {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
*///?} else {
import net.minecraft.core.Registry;
//?}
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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

//? if >=1.21.5 {
/*public class TrowelGameTests {
*///?} else {
public class TrowelGameTests implements FabricGameTest {
//?}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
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

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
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

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void tierStatsDurabilityAndFireResistance(GameTestHelper helper) {
		ItemStack iron = new ItemStack(ModItems.IRON_TROWEL);
		ItemStack gold = new ItemStack(ModItems.GOLDEN_TROWEL);
		ItemStack diamond = new ItemStack(ModItems.DIAMOND_TROWEL);
		ItemStack netherite = new ItemStack(ModItems.NETHERITE_TROWEL);

		helper.assertValueEqual(iron.getMaxDamage(), 250, "iron max durability");
		helper.assertValueEqual(gold.getMaxDamage(), 32, "golden max durability");
		helper.assertValueEqual(diamond.getMaxDamage(), 1561, "diamond max durability");
		helper.assertValueEqual(netherite.getMaxDamage(), 2031, "netherite max durability");

		//? if >=1.21.2 {
		/*helper.assertFalse(iron.has(DataComponents.DAMAGE_RESISTANT), "iron should not be fire resistant");
		helper.assertTrue(netherite.has(DataComponents.DAMAGE_RESISTANT), "netherite must be fire resistant");
		*///?} else {
		helper.assertFalse(iron.has(DataComponents.FIRE_RESISTANT), "iron should not be fire resistant");
		helper.assertTrue(netherite.has(DataComponents.FIRE_RESISTANT), "netherite must be fire resistant");
		//?}

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void anvilRepairAndEnchantmentSupport(GameTestHelper helper) {
		ItemStack iron = new ItemStack(ModItems.IRON_TROWEL);
		ItemStack gold = new ItemStack(ModItems.GOLDEN_TROWEL);
		ItemStack diamond = new ItemStack(ModItems.DIAMOND_TROWEL);
		ItemStack netherite = new ItemStack(ModItems.NETHERITE_TROWEL);

		//? if >=1.21.2 {
		/*helper.assertTrue(iron.isValidRepairItem(new ItemStack(Items.IRON_INGOT)), "iron repair");
		helper.assertFalse(iron.isValidRepairItem(new ItemStack(Items.DIAMOND)), "iron rejects diamond");
		helper.assertTrue(gold.isValidRepairItem(new ItemStack(Items.GOLD_INGOT)), "gold repair");
		helper.assertTrue(diamond.isValidRepairItem(new ItemStack(Items.DIAMOND)), "diamond repair");
		helper.assertTrue(netherite.isValidRepairItem(new ItemStack(Items.NETHERITE_INGOT)), "netherite repair");

		HolderLookup.RegistryLookup<Enchantment> enchants = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		Holder.Reference<Enchantment> unbreaking = enchants.getOrThrow(Enchantments.UNBREAKING);
		Holder.Reference<Enchantment> mending = enchants.getOrThrow(Enchantments.MENDING);
		*///?} else {
		helper.assertTrue(ModItems.IRON_TROWEL.isValidRepairItem(iron, new ItemStack(Items.IRON_INGOT)), "iron repair");
		helper.assertFalse(ModItems.IRON_TROWEL.isValidRepairItem(iron, new ItemStack(Items.DIAMOND)), "iron rejects diamond");
		helper.assertTrue(ModItems.GOLDEN_TROWEL.isValidRepairItem(gold, new ItemStack(Items.GOLD_INGOT)), "gold repair");
		helper.assertTrue(ModItems.DIAMOND_TROWEL.isValidRepairItem(diamond, new ItemStack(Items.DIAMOND)), "diamond repair");
		helper.assertTrue(ModItems.NETHERITE_TROWEL.isValidRepairItem(netherite, new ItemStack(Items.NETHERITE_INGOT)), "netherite repair");

		Registry<Enchantment> enchants = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
		Holder.Reference<Enchantment> unbreaking = enchants.getHolderOrThrow(Enchantments.UNBREAKING);
		Holder.Reference<Enchantment> mending = enchants.getHolderOrThrow(Enchantments.MENDING);
		//?}

		for (ItemStack stack : new ItemStack[] { iron, gold, diamond, netherite }) {
			helper.assertTrue(unbreaking.value().canEnchant(stack), stack + " should support Unbreaking");
			helper.assertTrue(mending.value().canEnchant(stack), stack + " should support Mending");
		}

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void allCraftingAndSmithingRecipesLoaded(GameTestHelper helper) {
		assertRecipeLoaded(helper, "iron_trowel", ModItems.IRON_TROWEL);
		assertRecipeLoaded(helper, "golden_trowel", ModItems.GOLDEN_TROWEL);
		assertRecipeLoaded(helper, "diamond_trowel", ModItems.DIAMOND_TROWEL);
		assertRecipeLoaded(helper, "netherite_trowel_smithing", ModItems.NETHERITE_TROWEL);

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void wallPresetRespectsHeightGradient(GameTestHelper helper) {
		List<ItemStack> palette = List.of(
			new ItemStack(Items.DEEPSLATE_BRICKS),
			new ItemStack(Items.STONE_BRICKS),
			new ItemStack(Items.MOSSY_STONE_BRICKS)
		);
		BlockPos origin = helper.absolutePos(new BlockPos(0, 1, 0));
		int yMin = origin.getY();
		int yMax = yMin + 12;
		TrowelConfig wallConfig = new TrowelConfig(TrowelPreset.WALL, yMin, yMax, false, 1337, false, Optional.empty());

		int bottomSum = 0;
		int topSum = 0;
		for (int x = 0; x < 10; x++) {
			ItemStack bottomPick = TrowelBlockSelector.selectStack(helper.getLevel(), origin.offset(x, 0, 0), palette, wallConfig);
			ItemStack topPick = TrowelBlockSelector.selectStack(helper.getLevel(), origin.offset(x, 12, 0), palette, wallConfig);
			bottomSum += palette.indexOf(bottomPick);
			topSum += palette.indexOf(topPick);
		}

		helper.assertTrue(
			bottomSum < topSum,
			"Expected bottom of wall to skew toward lower palette indices than top (bottomSum=" + bottomSum + ", topSum=" + topSum + ")"
		);

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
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

		cfg = cfg.withNextPreset();
		trowel.set(ModDataComponents.TROWEL_CONFIG, cfg);
		helper.assertTrue(
			trowel.get(ModDataComponents.TROWEL_CONFIG).preset() == TrowelPreset.RANDOM,
			"Next preset after WALL must wrap back to RANDOM"
		);

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void replaceModeSwapsBlockAndPreservesOrientation(GameTestHelper helper) {
		BlockPos relPos = new BlockPos(1, 1, 1);
		BlockState horizontalOakLog = Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
		helper.setBlock(relPos, horizontalOakLog);

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.IRON_TROWEL);
		trowel.set(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT.withToggledReplaceMode());
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);
		player.getInventory().setItem(1, new ItemStack(Items.SPRUCE_LOG, 10));

		BlockPos absPos = helper.absolutePos(relPos);
		boolean allowVanillaBreak = TrowelReplaceHandler.onBeforeBlockBreak(
			helper.getLevel(), player, absPos, helper.getBlockState(relPos), null
		);

		helper.assertFalse(allowVanillaBreak, "Replace handler should cancel vanilla break after replacing");
		BlockState after = helper.getBlockState(relPos);
		helper.assertTrue(after.is(Blocks.SPRUCE_LOG), "Expected OAK_LOG to be replaced by SPRUCE_LOG, got: " + after);
		helper.assertTrue(
			after.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.X,
			"Expected X axis orientation to be preserved"
		);
		helper.assertValueEqual(player.getInventory().getItem(1).getCount(), 9, "replacement block consumed");
		helper.assertValueEqual(trowel.getDamageValue(), 1, "trowel durability consumed on replace");

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void replaceModeProtectsChestsAndBedrock(GameTestHelper helper) {
		BlockPos chestRel = new BlockPos(1, 1, 1);
		BlockPos bedrockRel = new BlockPos(2, 1, 1);
		helper.setBlock(chestRel, Blocks.CHEST);
		helper.setBlock(bedrockRel, Blocks.BEDROCK);

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.DIAMOND_TROWEL);
		trowel.set(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT.withToggledReplaceMode());
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);
		player.getInventory().setItem(1, new ItemStack(Items.STONE, 10));

		BlockPos chestAbs = helper.absolutePos(chestRel);
		BlockPos bedrockAbs = helper.absolutePos(bedrockRel);

		TrowelReplaceHandler.onBeforeBlockBreak(
			helper.getLevel(), player, chestAbs, helper.getBlockState(chestRel), helper.getLevel().getBlockEntity(chestAbs)
		);
		TrowelReplaceHandler.onBeforeBlockBreak(
			helper.getLevel(), player, bedrockAbs, helper.getBlockState(bedrockRel), null
		);

		helper.assertBlockPresent(Blocks.CHEST, chestRel);
		helper.assertBlockPresent(Blocks.BEDROCK, bedrockRel);
		helper.assertValueEqual(trowel.getDamageValue(), 0, "no durability lost on protected blocks");

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void trowelHasMiningSpeedOnStoneDirtAndWood(GameTestHelper helper) {
		ItemStack iron = new ItemStack(ModItems.IRON_TROWEL);
		ItemStack diamond = new ItemStack(ModItems.DIAMOND_TROWEL);

		helper.assertTrue(iron.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 3.0F, "iron trowel mines stone faster");
		helper.assertTrue(iron.getDestroySpeed(Blocks.DIRT.defaultBlockState()) > 3.0F, "iron trowel mines dirt faster");
		helper.assertTrue(iron.getDestroySpeed(Blocks.OAK_PLANKS.defaultBlockState()) > 3.0F, "iron trowel mines wood faster");
		helper.assertTrue(
			diamond.getDestroySpeed(Blocks.STONE.defaultBlockState()) > iron.getDestroySpeed(Blocks.STONE.defaultBlockState()),
			"diamond trowel should mine faster than iron trowel"
		);

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void linkedChestDrawsFromBufferBeforeTopRow(GameTestHelper helper) {
		BlockPos chestRel = new BlockPos(1, 1, 1);
		BlockPos baseRel = new BlockPos(3, 1, 1);
		BlockPos placedRel = new BlockPos(3, 2, 1);
		helper.setBlock(chestRel, Blocks.CHEST);
		helper.setBlock(baseRel, Blocks.STONE);

		ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(chestRel));
		chest.setItem(0, new ItemStack(Items.STONE_BRICKS, 1)); // Top row palette (slot 0)
		chest.setItem(9, new ItemStack(Items.STONE_BRICKS, 5)); // Buffer row (slot 9)

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.IRON_TROWEL);
		GlobalPos chestGlobal = GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(chestRel));
		trowel.set(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT.withLinkedChest(chestGlobal));
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);

		BlockPos baseAbs = helper.absolutePos(baseRel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(baseAbs), Direction.UP, baseAbs, false);
		InteractionResult result = trowel.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

		helper.assertTrue(result.consumesAction(), "Expected linked placement to succeed");
		helper.assertBlockPresent(Blocks.STONE_BRICKS, placedRel);
		helper.assertValueEqual(chest.getItem(0).getCount(), 1, "top row palette slot unchanged");
		helper.assertValueEqual(chest.getItem(9).getCount(), 4, "buffer slot consumed 1");
		helper.assertValueEqual(trowel.getDamageValue(), 1, "trowel durability consumed");

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void linkedChestPaletteLockPreservesLastBlock(GameTestHelper helper) {
		BlockPos chestRel = new BlockPos(1, 1, 1);
		BlockPos baseRel = new BlockPos(3, 1, 1);
		BlockPos placedRel = new BlockPos(3, 2, 1);
		helper.setBlock(chestRel, Blocks.CHEST);
		helper.setBlock(baseRel, Blocks.STONE);

		ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(chestRel));
		chest.setItem(0, new ItemStack(Items.STONE_BRICKS, 1)); // Only 1 block left in top row, empty buffer!

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.IRON_TROWEL);
		GlobalPos chestGlobal = GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(chestRel));
		trowel.set(ModDataComponents.TROWEL_CONFIG, TrowelConfig.DEFAULT.withLinkedChest(chestGlobal));
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);

		BlockPos baseAbs = helper.absolutePos(baseRel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(baseAbs), Direction.UP, baseAbs, false);
		InteractionResult result = trowel.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

		helper.assertFalse(result.consumesAction(), "Expected palette lock to block placement when only 1 block remains");
		helper.assertBlockPresent(Blocks.AIR, placedRel);
		helper.assertValueEqual(chest.getItem(0).getCount(), 1, "last palette block must remain locked");
		helper.assertValueEqual(trowel.getDamageValue(), 0, "no durability lost when blocked");

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void linkedChestBlocksPlacementOutOfRange(GameTestHelper helper) {
		BlockPos baseRel = new BlockPos(1, 1, 1);
		BlockPos placedRel = new BlockPos(1, 2, 1);
		helper.setBlock(baseRel, Blocks.STONE);

		// Iron Trowel max range is 16 blocks -> link a chest 30 blocks away
		BlockPos farChestAbs = helper.absolutePos(baseRel).offset(30, 0, 0);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.IRON_TROWEL);
		trowel.set(
			ModDataComponents.TROWEL_CONFIG,
			TrowelConfig.DEFAULT.withLinkedChest(GlobalPos.of(helper.getLevel().dimension(), farChestAbs))
		);
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);

		BlockPos baseAbs = helper.absolutePos(baseRel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(baseAbs), Direction.UP, baseAbs, false);
		InteractionResult result = trowel.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

		helper.assertFalse(result.consumesAction(), "Expected out-of-range linked chest to block placement");
		helper.assertBlockPresent(Blocks.AIR, placedRel);

		helper.succeed();
	}

	//? if >=1.21.5 {
	/*@GameTest
	*///?} else {
	@GameTest(template = EMPTY_STRUCTURE)
	//?}
	public void linkedChestWorksWithReplaceMode(GameTestHelper helper) {
		BlockPos chestRel = new BlockPos(1, 1, 1);
		BlockPos targetRel = new BlockPos(3, 1, 1);
		helper.setBlock(chestRel, Blocks.CHEST);
		helper.setBlock(targetRel, Blocks.STONE);

		ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(chestRel));
		chest.setItem(0, new ItemStack(Items.COBBLESTONE, 1));
		chest.setItem(9, new ItemStack(Items.COBBLESTONE, 4));

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack trowel = new ItemStack(ModItems.DIAMOND_TROWEL);
		GlobalPos chestGlobal = GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(chestRel));
		trowel.set(
			ModDataComponents.TROWEL_CONFIG,
			TrowelConfig.DEFAULT.withLinkedChest(chestGlobal).withToggledReplaceMode()
		);
		player.setItemInHand(InteractionHand.MAIN_HAND, trowel);

		BlockPos targetAbs = helper.absolutePos(targetRel);
		TrowelReplaceHandler.onBeforeBlockBreak(
			helper.getLevel(), player, targetAbs, helper.getBlockState(targetRel), null
		);

		helper.assertBlockPresent(Blocks.COBBLESTONE, targetRel);
		helper.assertValueEqual(chest.getItem(0).getCount(), 1, "top row palette preserved on replace");
		helper.assertValueEqual(chest.getItem(9).getCount(), 3, "buffer consumed 1 on replace");
		helper.assertValueEqual(trowel.getDamageValue(), 1, "durability consumed on linked replace");

		helper.succeed();
	}

	private static void assertRecipeLoaded(GameTestHelper helper, String recipeName, Item expectedItem) {
		//? if >=1.21.2 {
		/*RecipeHolder<?> holder = helper.getLevel()
			.recipeAccess()
			.byKey(ResourceKey.create(Registries.RECIPE, AntonsTrowel.id(recipeName)))
			.orElse(null);
		helper.assertTrue(holder != null, "Recipe missing: " + recipeName);
		*///?} else {
		RecipeHolder<?> holder = helper.getLevel().getRecipeManager().byKey(AntonsTrowel.id(recipeName)).orElse(null);
		helper.assertTrue(holder != null, "Recipe missing: " + recipeName);
		ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
		helper.assertTrue(result.is(expectedItem), "Recipe " + recipeName + " returned unexpected item: " + result);
		//?}
	}
}
