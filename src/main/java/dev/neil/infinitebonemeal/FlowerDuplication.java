package dev.neil.infinitebonemeal;

import dev.neil.infinitebonemeal.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One-block flowers behave like the two-block tall ones: bone meal makes them drop a copy of themselves.
 * Hand use: vanilla Bone Meal (consumed as usual) and Infinite Bone Meal (never consumed).
 * Dispenser: Infinite Bone Meal only (see ModDispenserBehaviors).
 */
public final class FlowerDuplication {
	private FlowerDuplication() {
	}

	public static void initialize() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			// The callback runs before the spectator check, so do it ourselves.
			if (player.isSpectator()) {
				return InteractionResult.PASS;
			}

			ItemStack held = player.getItemInHand(hand);
			boolean infinite = held.is(ModItems.INFINITE_BONE_MEAL);
			if (!infinite && !held.is(Items.BONE_MEAL)) {
				return InteractionResult.PASS;
			}

			BlockPos pos = hitResult.getBlockPos();
			if (!isSmallFlower(level.getBlockState(pos))) {
				return InteractionResult.PASS;
			}

			if (!level.isClientSide()) {
				duplicate(level, pos, level.getBlockState(pos));
				if (!infinite && !player.isCreative()) {
					held.shrink(1);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}

	public static boolean isSmallFlower(BlockState state) {
		return state.is(BlockTags.SMALL_FLOWERS);
	}

	/** Server side: drops one copy of the flower and plays the bone meal particles. */
	public static void duplicate(Level level, BlockPos pos, BlockState flower) {
		Block.popResource(level, pos, new ItemStack(flower.getBlock()));
		level.levelEvent(1505, pos, 15);
	}
}
