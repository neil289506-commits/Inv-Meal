package dev.neil.infinitebonemeal.item;

import dev.neil.infinitebonemeal.InfiniteBoneMeal;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ModItems {
	public static final ResourceKey<Item> INFINITE_BONE_MEAL_KEY = ResourceKey.create(
			Registries.ITEM, InfiniteBoneMeal.id("infinite_bone_meal"));

	public static final Item INFINITE_BONE_MEAL = register(
			INFINITE_BONE_MEAL_KEY,
			InfiniteBoneMealItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	);

	private ModItems() {
	}

	// Same pattern as the Fabric docs for 26.2 ("Creating Your First Item").
	private static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		Item item = itemFactory.apply(settings.setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		return item;
	}

	public static void initialize() {
	}
}
