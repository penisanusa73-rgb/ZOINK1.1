package com.example.zoinkmod.block;

import com.example.zoinkmod.entity.ZoinkEntity;
import com.example.zoinkmod.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Правое яйцо Зоинка. Поставь его на землю: оно трескается в три стадии
 * и из него вылупляется малыш Зоинк (он потом вырастает во взрослого).
 */
public class ZoinkEggBlock extends Block {
	public static final IntegerProperty HATCH = IntegerProperty.create("hatch", 0, 2);

	/** Время одной стадии в тиках (20 тиков = 1 секунда): от 1 до 2 минут. Всего 3-6 минут до малыша. */
	public static final int MIN_STAGE_TICKS = 1200;
	public static final int MAX_STAGE_TICKS = 2400;

	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0);

	public ZoinkEggBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HATCH);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	private static int nextDelay(RandomSource random) {
		return MIN_STAGE_TICKS + random.nextInt(MAX_STAGE_TICKS - MIN_STAGE_TICKS + 1);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide()) {
			level.scheduleTick(pos, this, nextDelay(level.getRandom()));
		}
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int stage = state.getValue(HATCH);

		if (stage < 2) {
			level.playSound(null, pos, SoundEvents.MUD_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
			level.setBlock(pos, state.setValue(HATCH, stage + 1), 2);
			level.scheduleTick(pos, this, nextDelay(random));
			return;
		}

		// Последняя стадия: яйцо лопается, выходит малыш.
		level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.0F, 1.3F);
		level.removeBlock(pos, false);

		ZoinkEntity baby = new ZoinkEntity(ModEntities.ZOINK, level);
		baby.makeBaby();
		baby.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		level.addFreshEntity(baby);
	}
}
