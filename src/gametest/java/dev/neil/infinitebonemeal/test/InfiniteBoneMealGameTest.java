package dev.neil.infinitebonemeal.test;

import dev.neil.infinitebonemeal.InfiniteBoneMeal;
import dev.neil.infinitebonemeal.block.InfiniteCompressorBlock;
import dev.neil.infinitebonemeal.block.InfiniteCompressorBlockEntity;
import dev.neil.infinitebonemeal.block.ModBlockEntities;
import dev.neil.infinitebonemeal.block.ModBlocks;
import dev.neil.infinitebonemeal.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Real in-game tests: Fabric starts a dedicated server with the mod loaded and runs these.
 * Positions passed to GameTestHelper are relative to the (empty, 8x8x8) test structure.
 */
public class InfiniteBoneMealGameTest {
	/**
	 * A mock player that is really connected (the mod sends overlay messages to the player, which needs a connection)
	 * and is in survival mode (so item consumption is tested for real).
	 * makeMockServerPlayerInLevel() is the only connected mock player that exists on every target version (26.1 - 26.3);
	 * it is deprecated for removal on 26.2+, hence the suppression.
	 */
	@SuppressWarnings("removal")
	private static ServerPlayer survivalPlayer(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		return player;
	}

	private static BlockHitResult hit(GameTestHelper helper, BlockPos rel) {
		BlockPos abs = helper.absolutePos(rel);
		return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
	}

	private static void tickCompressor(ServerLevel level, BlockPos abs, InfiniteCompressorBlockEntity be, int ticks) {
		for (int i = 0; i < ticks; i++) {
			InfiniteCompressorBlockEntity.serverTick(level, abs, level.getBlockState(abs), be);
		}
	}

	@GameTest
	public void registrationIsComplete(GameTestHelper helper) {
		helper.assertTrue(
				InfiniteBoneMeal.id("infinite_bone_meal").equals(BuiltInRegistries.ITEM.getKey(ModItems.INFINITE_BONE_MEAL)),
				"infinite_bone_meal item not registered under the expected id");
		helper.assertTrue(
				InfiniteBoneMeal.id("nether_star_block").equals(BuiltInRegistries.BLOCK.getKey(ModBlocks.NETHER_STAR_BLOCK)),
				"nether_star_block not registered");
		helper.assertTrue(
				InfiniteBoneMeal.id("infinite_compressor").equals(BuiltInRegistries.BLOCK.getKey(ModBlocks.INFINITE_COMPRESSOR)),
				"infinite_compressor not registered");
		helper.assertTrue(
				InfiniteBoneMeal.id("nether_star_block").equals(BuiltInRegistries.ITEM.getKey(ModBlocks.NETHER_STAR_BLOCK.asItem())),
				"nether_star_block has no BlockItem");
		helper.assertTrue(
				InfiniteBoneMeal.id("infinite_compressor").equals(BuiltInRegistries.ITEM.getKey(ModBlocks.INFINITE_COMPRESSOR.asItem())),
				"infinite_compressor has no BlockItem");
		helper.assertTrue(
				InfiniteBoneMeal.id("infinite_compressor").equals(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlockEntities.INFINITE_COMPRESSOR)),
				"block entity type not registered");
		helper.succeed();
	}

	@GameTest
	public void recipesLoadAndCraftCorrectly(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		RecipeManager recipes = level.getServer().getRecipeManager();

		for (String name : List.of("nether_star_block", "nether_star_from_block", "infinite_compressor")) {
			helper.assertTrue(
					recipes.byKey(ResourceKey.create(Registries.RECIPE, InfiniteBoneMeal.id(name))).isPresent(),
					"recipe not loaded: " + name);
		}

		// 9 Nether Stars -> 1 Nether Star Block
		List<ItemStack> stars = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			stars.add(new ItemStack(Items.NETHER_STAR));
		}
		CraftingInput starGrid = CraftingInput.of(3, 3, stars);
		Optional<RecipeHolder<CraftingRecipe>> toBlock = recipes.getRecipeFor(RecipeType.CRAFTING, starGrid, level);
		helper.assertTrue(toBlock.isPresent(), "9 nether stars do not craft anything");
		ItemStack block = toBlock.get().value().assemble(starGrid);
		helper.assertTrue(block.is(ModBlocks.NETHER_STAR_BLOCK.asItem()) && block.getCount() == 1,
				"9 nether stars should give exactly 1 nether star block, got " + block);

		// Nether Star Block -> 9 Nether Stars
		CraftingInput blockGrid = CraftingInput.of(1, 1, List.of(new ItemStack(ModBlocks.NETHER_STAR_BLOCK)));
		Optional<RecipeHolder<CraftingRecipe>> back = recipes.getRecipeFor(RecipeType.CRAFTING, blockGrid, level);
		helper.assertTrue(back.isPresent(), "nether star block does not uncraft");
		ItemStack nine = back.get().value().assemble(blockGrid);
		helper.assertTrue(nine.is(Items.NETHER_STAR) && nine.getCount() == 9,
				"nether star block should give 9 nether stars, got " + nine);

		// Infinite Compressor
		ItemStack o = new ItemStack(Items.OBSIDIAN);
		ItemStack i = new ItemStack(Items.IRON_BLOCK);
		ItemStack s = new ItemStack(Items.NETHER_STAR);
		CraftingInput machineGrid = CraftingInput.of(3, 3, List.of(o, i, o, i, s, i, o, i, o));
		Optional<RecipeHolder<CraftingRecipe>> machine = recipes.getRecipeFor(RecipeType.CRAFTING, machineGrid, level);
		helper.assertTrue(machine.isPresent(), "compressor recipe does not match its pattern");
		helper.assertTrue(machine.get().value().assemble(machineGrid).is(ModBlocks.INFINITE_COMPRESSOR.asItem()),
				"compressor recipe gives the wrong item");

		// Infinite Bone Meal must be consumed when used as a crafting ingredient (vanilla behaviour).
		helper.assertTrue(ModItems.INFINITE_BONE_MEAL.getCraftingRemainder() == null,
				"infinite bone meal must not leave a crafting remainder");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void compressorFullCycle(GameTestHelper helper) {
		BlockPos rel = new BlockPos(1, 1, 1);
		BlockPos abs = helper.absolutePos(rel);
		ServerLevel level = helper.getLevel();
		helper.setBlock(rel, ModBlocks.INFINITE_COMPRESSOR);
		ServerPlayer player = survivalPlayer(helper);
		BlockHitResult hit = hit(helper, rel);

		// Idle + empty hand: the click must fall through.
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		InteractionResult idleClick = helper.getBlockState(rel).useWithoutItem(level, player, hit);
		helper.assertTrue(!idleClick.consumesAction(), "idle machine should not consume an empty-hand click");
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_IDLE);

		// Insert one Nether Star Block.
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.NETHER_STAR_BLOCK, 1));
		InteractionResult insert = helper.getBlockState(rel).useWithoutItem(level, player, hit);
		helper.assertTrue(insert.consumesAction(), "inserting a nether star block should succeed");
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_WORKING);
		helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
				"the nether star block should have been consumed (survival mock player)");

		// Clicking while working only shows progress.
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		helper.getBlockState(rel).useWithoutItem(level, player, hit);
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_WORKING);

		// Exactly 72000 ticks.
		InfiniteCompressorBlockEntity be = helper.getBlockEntity(rel, InfiniteCompressorBlockEntity.class);
		helper.assertTrue(InfiniteCompressorBlockEntity.PROCESS_TICKS == 72000, "process time must be 72000 ticks");
		helper.assertTrue(be.getTicksLeft() == 72000, "counter should start at 72000, was " + be.getTicksLeft());
		tickCompressor(level, abs, be, 71999);
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_WORKING);
		helper.assertTrue(be.getTicksLeft() == 1, "1 tick should remain after 71999 ticks, was " + be.getTicksLeft());
		tickCompressor(level, abs, be, 1);
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_READY);

		// Collect.
		InteractionResult collect = helper.getBlockState(rel).useWithoutItem(level, player, hit);
		helper.assertTrue(collect.consumesAction(), "collecting should succeed");
		helper.assertBlockProperty(rel, InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_IDLE);
		helper.assertItemEntityPresent(ModItems.INFINITE_BONE_MEAL, rel, 3.0);
		helper.succeed();
	}

	@GameTest
	public void miningReturnsContents(GameTestHelper helper) {
		BlockPos rel = new BlockPos(1, 1, 1);
		BlockPos abs = helper.absolutePos(rel);
		ServerLevel level = helper.getLevel();
		helper.setBlock(rel, ModBlocks.INFINITE_COMPRESSOR);
		ServerPlayer player = survivalPlayer(helper);

		InfiniteCompressorBlockEntity be = helper.getBlockEntity(rel, InfiniteCompressorBlockEntity.class);
		be.start(level, abs, helper.getBlockState(rel));
		BlockState working = helper.getBlockState(rel);
		((InfiniteCompressorBlock) working.getBlock()).playerWillDestroy(level, abs, working, player);
		helper.assertItemEntityPresent(ModBlocks.NETHER_STAR_BLOCK.asItem(), rel, 3.0);
		helper.succeed();
	}

	@GameTest
	public void infiniteBoneMealNotConsumedByHand(GameTestHelper helper) {
		BlockPos farmland = new BlockPos(1, 1, 1);
		BlockPos wheat = new BlockPos(1, 2, 1);
		helper.setBlock(farmland, Blocks.FARMLAND);
		helper.setBlock(wheat, Blocks.WHEAT);
		ServerPlayer player = survivalPlayer(helper);

		ItemStack meal = new ItemStack(ModItems.INFINITE_BONE_MEAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, meal);
		InteractionResult result = meal.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(helper, wheat)));

		helper.assertTrue(result.consumesAction(), "bone meal should have been applied to the wheat");
		helper.assertTrue(helper.getBlockState(wheat).getValue(BlockStateProperties.AGE_7) > 0, "wheat did not grow");
		helper.assertTrue(!meal.isEmpty() && meal.getCount() == 1, "infinite bone meal was used up, count=" + meal.getCount());
		helper.succeed();
	}

	@GameTest
	public void boneMealDuplicatesSmallFlowers(GameTestHelper helper) {
		BlockPos flower = new BlockPos(1, 1, 1);
		helper.setBlock(flower, Blocks.DANDELION);
		ServerPlayer player = survivalPlayer(helper);
		ServerLevel level = helper.getLevel();

		// Vanilla bone meal: duplicates and is consumed.
		ItemStack vanilla = new ItemStack(Items.BONE_MEAL, 2);
		player.setItemInHand(InteractionHand.MAIN_HAND, vanilla);
		InteractionResult first = UseBlockCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, hit(helper, flower));
		helper.assertTrue(first.consumesAction(), "vanilla bone meal on a dandelion should be handled");
		helper.assertTrue(vanilla.getCount() == 1, "vanilla bone meal should lose exactly 1, count=" + vanilla.getCount());

		// Infinite bone meal: duplicates and is NOT consumed.
		ItemStack infinite = new ItemStack(ModItems.INFINITE_BONE_MEAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, infinite);
		InteractionResult second = UseBlockCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, hit(helper, flower));
		helper.assertTrue(second.consumesAction(), "infinite bone meal on a dandelion should be handled");
		helper.assertTrue(infinite.getCount() == 1 && !infinite.isEmpty(), "infinite bone meal was consumed");

		helper.assertItemEntityCountIs(Items.DANDELION, flower, 3.0, 2);
		helper.assertBlockPresent(Blocks.DANDELION, flower);

		// Something that is not a small flower must be left to vanilla.
		BlockPos stone = new BlockPos(2, 1, 1);
		helper.setBlock(stone, Blocks.STONE);
		InteractionResult ignored = UseBlockCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, hit(helper, stone));
		helper.assertTrue(!ignored.consumesAction(), "stone must not be treated as a flower");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void dispenserDoesNotConsumeInfiniteBoneMeal(GameTestHelper helper) {
		BlockPos dispenser = new BlockPos(1, 1, 1);
		BlockPos farmland = new BlockPos(2, 0, 1);
		BlockPos wheat = new BlockPos(2, 1, 1);
		helper.setBlock(farmland, Blocks.FARMLAND);
		helper.setBlock(wheat, Blocks.WHEAT);
		helper.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
		helper.getBlockEntity(dispenser, DispenserBlockEntity.class).setItem(0, new ItemStack(ModItems.INFINITE_BONE_MEAL));
		// Power the dispenser last so the first pulse sees everything in place.
		helper.setBlock(new BlockPos(1, 2, 1), Blocks.REDSTONE_BLOCK);

		helper.runAfterDelay(15, () -> {
			helper.assertTrue(helper.getBlockState(wheat).getValue(BlockStateProperties.AGE_7) > 0,
					"the dispenser did not apply the bone meal to the wheat");
			ItemStack left = helper.getBlockEntity(dispenser, DispenserBlockEntity.class).getItem(0);
			helper.assertTrue(left.is(ModItems.INFINITE_BONE_MEAL) && left.getCount() == 1,
					"the dispenser consumed the infinite bone meal, slot now: " + left);
			helper.succeed();
		});
	}
}
