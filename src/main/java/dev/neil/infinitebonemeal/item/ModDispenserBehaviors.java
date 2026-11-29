package dev.neil.infinitebonemeal.item;

import dev.neil.infinitebonemeal.FlowerDuplication;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ModDispenserBehaviors {
	private ModDispenserBehaviors() {
	}

	public static void initialize() {
		// Mirrors vanilla's Items.BONE_MEAL dispenser behaviour, but works on a 1-item copy
		// and returns the original stack untouched, so nothing is ever consumed.
		DispenserBlock.registerBehavior(ModItems.INFINITE_BONE_MEAL, new OptionalDispenseItemBehavior() {
			@Override
			protected ItemStack execute(BlockSource source, ItemStack dispensed) {
				this.setSuccess(true);
				Level level = source.level();
				BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

				BlockState targetState = level.getBlockState(target);
				if (FlowerDuplication.isSmallFlower(targetState)) {
					if (!level.isClientSide()) {
						FlowerDuplication.duplicate(level, target, targetState);
					}
					return dispensed;
				}

				ItemStack probe = dispensed.copyWithCount(1);

				if (!BoneMealItem.growCrop(probe, level, target) && !BoneMealItem.growWaterPlant(probe, level, target, null)) {
					this.setSuccess(false);
				} else if (!level.isClientSide()) {
					level.levelEvent(1505, target, 15);
				}

				return dispensed;
			}
		});
	}
}
