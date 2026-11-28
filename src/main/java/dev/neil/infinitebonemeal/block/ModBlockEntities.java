package dev.neil.infinitebonemeal.block;

import dev.neil.infinitebonemeal.InfiniteBoneMeal;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<InfiniteCompressorBlockEntity> INFINITE_COMPRESSOR = register(
			"infinite_compressor", InfiniteCompressorBlockEntity::new, ModBlocks.INFINITE_COMPRESSOR);

	private ModBlockEntities() {
	}

	// Same shape as the "Block Entities" page of the 26.2 Fabric docs.
	private static <T extends BlockEntity> BlockEntityType<T> register(
			String name,
			FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
			Block... blocks
	) {
		Identifier id = InfiniteBoneMeal.id(name);
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
	}

	public static void initialize() {
	}
}
