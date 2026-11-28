package dev.neil.infinitebonemeal.block;

import dev.neil.infinitebonemeal.InfiniteBoneMeal;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final Block NETHER_STAR_BLOCK = register(
			"nether_star_block",
			Block::new,
			BlockBehaviour.Properties.of()
					.strength(5.0F, 6.0F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.METAL)
	);

	public static final Block INFINITE_COMPRESSOR = register(
			"infinite_compressor",
			InfiniteCompressorBlock::new,
			BlockBehaviour.Properties.of()
					.strength(5.0F, 6.0F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.METAL)
					.lightLevel(state -> switch (state.getValue(InfiniteCompressorBlock.PHASE)) {
						case InfiniteCompressorBlock.PHASE_WORKING -> 7;
						case InfiniteCompressorBlock.PHASE_READY -> 12;
						default -> 0;
					})
	);

	private ModBlocks() {
	}

	/**
	 * Registers the block and its BlockItem. Equivalent to the BlockItemId-based helper in the
	 * 26.2 Fabric docs, written with plain ResourceKeys so it needs no extra helper classes.
	 */
	private static Block register(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
		Identifier id = InfiniteBoneMeal.id(name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

		Block block = blockFactory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);

		return block;
	}

	public static void initialize() {
	}
}
