package dev.neil.infinitebonemeal.block;

import dev.neil.infinitebonemeal.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class InfiniteCompressorBlockEntity extends BlockEntity {
	/** 72000 game ticks = 1 hour at 20 TPS. Lower this to test quickly. */
	public static final int PROCESS_TICKS = 72000;

	private int ticksLeft = 0;

	public InfiniteCompressorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.INFINITE_COMPRESSOR, pos, state);
	}

	public int getTicksLeft() {
		return this.ticksLeft;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, InfiniteCompressorBlockEntity compressor) {
		if (state.getValue(InfiniteCompressorBlock.PHASE) != InfiniteCompressorBlock.PHASE_WORKING) {
			return;
		}

		compressor.ticksLeft--;
		if (compressor.ticksLeft <= 0) {
			compressor.ticksLeft = 0;
			level.setBlock(pos, state.setValue(InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_READY), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.0F);
			compressor.setChanged();
		} else if (compressor.ticksLeft % 20 == 0) {
			// Keep the chunk marked dirty so progress survives a world save / unload.
			compressor.setChanged();
		}
	}

	public void start(Level level, BlockPos pos, BlockState state) {
		this.ticksLeft = PROCESS_TICKS;
		level.setBlock(pos, state.setValue(InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_WORKING), Block.UPDATE_ALL);
		this.setChanged();
	}

	/** Hands out the finished Infinite Bone Meal and resets the machine. */
	public void collect(Level level, BlockPos pos, BlockState state, Direction face) {
		Block.popResourceFromFace(level, pos, face, new ItemStack(ModItems.INFINITE_BONE_MEAL));
		this.ticksLeft = 0;
		level.setBlock(pos, state.setValue(InfiniteCompressorBlock.PHASE, InfiniteCompressorBlock.PHASE_IDLE), Block.UPDATE_ALL);
		this.setChanged();
	}

	/** Drops whatever is inside (called when the machine is mined). Does not touch the block state. */
	public void dropContents(Level level, BlockPos pos, BlockState state, Direction face) {
		switch (state.getValue(InfiniteCompressorBlock.PHASE)) {
			case InfiniteCompressorBlock.PHASE_WORKING ->
					Block.popResourceFromFace(level, pos, face, new ItemStack(ModBlocks.NETHER_STAR_BLOCK));
			case InfiniteCompressorBlock.PHASE_READY ->
					Block.popResourceFromFace(level, pos, face, new ItemStack(ModItems.INFINITE_BONE_MEAL));
			default -> {
			}
		}
		this.ticksLeft = 0;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		output.putInt("ticks_left", this.ticksLeft);
		super.saveAdditional(output);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.ticksLeft = input.getIntOr("ticks_left", 0);
	}
}
