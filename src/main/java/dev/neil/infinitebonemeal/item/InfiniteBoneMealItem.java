package dev.neil.infinitebonemeal.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Behaves exactly like vanilla Bone Meal, but is never used up:
 * <ul>
 *   <li>hand use: the stack count is restored after vanilla's logic ran</li>
 *   <li>dispenser: see {@link ModDispenserBehaviors}</li>
 *   <li>crafting: consumed like any normal ingredient (by design)</li>
 * </ul>
 */
public class InfiniteBoneMealItem extends BoneMealItem {
	public InfiniteBoneMealItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		ItemStack stack = context.getItemInHand();
		int countBefore = stack.getCount();
		InteractionResult result = super.useOn(context);
		// Vanilla BoneMealItem.growCrop()/growWaterPlant() call stack.shrink(1). Undo that.
		stack.setCount(countBefore);
		return result;
	}
}
