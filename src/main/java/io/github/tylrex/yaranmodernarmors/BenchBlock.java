package io.github.tylrex.yaranmodernarmors;

import net.minecraft.core.Direction;
import io.github.tylrex.yaranmodernarmors.bench.BenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class BenchBlock extends Block {
    private static final VoxelShape[] SHAPES = new VoxelShape[4];
    static {
        for (int facing = 0; facing < 4; facing++) {
            VoxelShape shape = box(0, 11.5, 0, 16, 13.5, 16);
            for (var part : new double[][] {
                    {.25, 0, .75, 2.75, 11.5, 3.25}, {.25, 0, 12.75, 2.75, 11.5, 15.25},
                    {13.25, 0, .75, 15.75, 11.5, 3.25}, {13.25, 0, 12.75, 15.75, 11.5, 15.25},
                    {.75, 2, 2.5, 15.25, 3, 14.5}, {.75, 7, 1, 15.25, 11.5, 14.5},
                    {3, 3, 3.5, 13, 6, 11.5}, {7, 13.5, 11, 14, 16, 14}}) {
                for (int i = 0; i < facing; i++) {
                    part = new double[]{16 - part[5], part[1], part[0], 16 - part[2], part[4], part[3]};
                }
                shape = Shapes.or(shape, box(part[0], part[1], part[2], part[3], part[4], part[5]));
            }
            SHAPES[facing] = shape;
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[(state.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue() + 2) % 4];
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!level.isClientSide && !replacement.is(this)) {
            for (Player player : level.players()) {
                if (player.containerMenu instanceof BenchMenu menu && menu.at(pos)) player.closeContainer();
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new BenchMenu(id, inventory, pos), getName()), pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public BenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }
}
