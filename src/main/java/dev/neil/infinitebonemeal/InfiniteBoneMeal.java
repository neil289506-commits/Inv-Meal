package dev.neil.infinitebonemeal;

import dev.neil.infinitebonemeal.block.ModBlockEntities;
import dev.neil.infinitebonemeal.block.ModBlocks;
import dev.neil.infinitebonemeal.item.ModDispenserBehaviors;
import dev.neil.infinitebonemeal.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

public class InfiniteBoneMeal implements ModInitializer {
	public static final String MOD_ID = "infinite_bone_meal";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		// Order matters: block entity type needs the blocks, the compressor block reads the items at runtime only.
		ModBlocks.initialize();
		ModItems.initialize();
		ModBlockEntities.initialize();
		ModDispenserBehaviors.initialize();
		FlowerDuplication.initialize();

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
				.register(tab -> tab.accept(ModItems.INFINITE_BONE_MEAL));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(tab -> tab.accept(ModBlocks.NETHER_STAR_BLOCK.asItem()));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(tab -> tab.accept(ModBlocks.INFINITE_COMPRESSOR.asItem()));
	}
}
