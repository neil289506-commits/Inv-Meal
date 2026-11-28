package dev.neil.infinitebonemeal.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Infinite Compressor.
 *
 * Right-click with a Nether Star Block to start. After {@link InfiniteCompressorBlockEntity#PROCESS_TICKS}
 * ticks the machine is READY; right-click it again to collect the Infinite Bone Meal.
 * The current phase lives in the block state (so the client can render it and it needs no syncing);
 * only the remaining tick counter lives in the block entity.
 */
public class InfiniteCompressorBlock extends BaseEntityBlock {
	public static final int PHASE_IDLE = 0;
	public static final int PHASE_WORKING = 1;
	public static final int PHASE_READY = 2;

	public static final IntegerProperty PHASE = IntegerProperty.create("phase", PHASE_IDLE, PHASE_READY);

	public static final MapCodec<InfiniteCompressorBlock> CODEC = simpleCodec(InfiniteCompressorBlock::new);

	public InfiniteCompressorBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(PHASE, PHASE_IDLE));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PHASE);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new InfiniteCompressorBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return createTickerHelper(type, ModBlockEntities.INFINITE_COMPRESSOR, InfiniteCompressorBlockEntity::serverTick);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		int phase = state.getValue(PHASE);
		ItemStack input = findNetherStarBlock(player);

		// Idle machine and nothing useful in hand: let the click fall through (e.g. block placing).
		if (phase == PHASE_IDLE && input.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof InfiniteCompressorBlockEntity compressor)) {
			return InteractionResult.PASS;
		}

		switch (phase) {
			case PHASE_IDLE -> {
				if (!player.isCreative()) {
					input.shrink(1);
				}
				compressor.start(level, pos, state);
				level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
				player.sendOverlayMessage(Component.translatable("message.infinite_bone_meal.started"));
			}
			case PHASE_WORKING -> {
				int ticksLeft = compressor.getTicksLeft();
				int percent = (InfiniteCompressorBlockEntity.PROCESS_TICKS - ticksLeft) * 100
						/ InfiniteCompressorBlockEntity.PROCESS_TICKS;
				int secondsLeft = ticksLeft / 20;
				String time = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60);
				player.sendOverlayMessage(Component.translatable("message.infinite_bone_meal.progress", percent, time));
			}
			default -> {
				compressor.collect(level, pos, state, hit.getDirection());
				level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Returns the held Nether Star Block (main hand first, then off hand), or an empty stack. */
	private static ItemStack findNetherStarBlock(Player player) {
		ItemStack main = player.getMainHandItem();
		if (main.is(ModBlocks.NETHER_STAR_BLOCK.asItem())) {
			return main;
		}
		ItemStack off = player.getOffhandItem();
		if (off.is(ModBlocks.NETHER_STAR_BLOCK.asItem())) {
			return off;
		}
		return ItemStack.EMPTY;
	}

	/** Gives the contents back when the machine is mined, so a running batch is never lost. */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof InfiniteCompressorBlockEntity compressor) {
			compressor.dropContents(level, pos, state, Direction.UP);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}
}
