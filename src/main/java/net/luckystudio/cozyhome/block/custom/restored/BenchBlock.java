package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.HorizontalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class BenchBlock extends Block implements SeatBlock, Waterloggable {
    public static final MapCodec<BenchBlock> CODEC = createCodec(BenchBlock::new);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final EnumProperty<HorizontalLinearConnectionBlock> HORIZONTAL_CONNECTION = ModProperties.HORIZONTAL_CONNECTION;
    public static final BooleanProperty TRIGGERED = Properties.TRIGGERED;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;

    private static final VoxelShape NORTH_SHAPE = VoxelShapes.union(
            Block.createCuboidShape(0, 6, 1, 16, 9, 15),
            Block.createCuboidShape(0, 9, 13, 16, 19, 15),
            Block.createCuboidShape(1, 0, 2, 4, 6, 5),
            Block.createCuboidShape(12, 0, 2, 15, 6, 5),
            Block.createCuboidShape(1, 0, 11, 4, 6, 14),
            Block.createCuboidShape(12, 0, 11, 15, 6, 14));
    private static final VoxelShape SOUTH_SHAPE = VoxelShapes.union(
            Block.createCuboidShape(0, 6, 1, 16, 9, 15),
            Block.createCuboidShape(0, 9, 1, 16, 19, 3),
            Block.createCuboidShape(1, 0, 2, 4, 6, 5),
            Block.createCuboidShape(12, 0, 2, 15, 6, 5),
            Block.createCuboidShape(1, 0, 11, 4, 6, 14),
            Block.createCuboidShape(12, 0, 11, 15, 6, 14));
    private static final VoxelShape EAST_SHAPE = VoxelShapes.union(
            Block.createCuboidShape(1, 6, 0, 15, 9, 16),
            Block.createCuboidShape(1, 9, 0, 3, 19, 16),
            Block.createCuboidShape(2, 0, 1, 5, 6, 4),
            Block.createCuboidShape(11, 0, 1, 14, 6, 4),
            Block.createCuboidShape(2, 0, 12, 5, 6, 15),
            Block.createCuboidShape(11, 0, 12, 14, 6, 15));
    private static final VoxelShape WEST_SHAPE = VoxelShapes.union(
            Block.createCuboidShape(1, 6, 0, 15, 9, 16),
            Block.createCuboidShape(13, 9, 0, 15, 19, 16),
            Block.createCuboidShape(2, 0, 1, 5, 6, 4),
            Block.createCuboidShape(11, 0, 1, 14, 6, 4),
            Block.createCuboidShape(2, 0, 12, 5, 6, 15),
            Block.createCuboidShape(11, 0, 12, 14, 6, 15));

    public BenchBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(HORIZONTAL_CONNECTION, HorizontalLinearConnectionBlock.SINGLE)
                .with(TRIGGERED, false)
                .with(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HORIZONTAL_CONNECTION, TRIGGERED, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        FluidState fluidState = ctx.getWorld().getFluidState(ctx.getBlockPos());
        BlockState state = getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(TRIGGERED, false)
                .with(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
        return state.with(HORIZONTAL_CONNECTION, getConnection(state, ctx.getWorld(), ctx.getBlockPos()));
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return state.with(HORIZONTAL_CONNECTION, getConnection(state, world, pos));
    }

    private static HorizontalLinearConnectionBlock getConnection(BlockState state, WorldAccess world, BlockPos pos) {
        Direction facing = state.get(FACING);
        Direction leftDirection = facing.rotateYClockwise();
        Direction rightDirection = facing.rotateYCounterclockwise();
        boolean left = isMatchingBench(world.getBlockState(pos.offset(leftDirection)), facing);
        boolean right = isMatchingBench(world.getBlockState(pos.offset(rightDirection)), facing);
        if (left && right) return HorizontalLinearConnectionBlock.MIDDLE;
        if (left) return HorizontalLinearConnectionBlock.LEFT;
        if (right) return HorizontalLinearConnectionBlock.RIGHT;
        return HorizontalLinearConnectionBlock.SINGLE;
    }

    private static boolean isMatchingBench(BlockState state, Direction facing) {
        return state.getBlock() instanceof BenchBlock && state.contains(FACING) && state.get(FACING) == facing;
    }

    private static VoxelShape getShape(BlockState state) {
        return switch (state.get(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getShape(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getShape(state);
    }

    @Override
    protected VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos) {
        return VoxelShapes.empty();
    }

    @Override
    protected boolean hasSidedTransparency(BlockState state) {
        return true;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        return SeatBlock.sitDown(state, world, pos, player);
    }

    @Override
    public float getSeatRotation(BlockState state, World world, BlockPos pos) {
        return state.get(FACING).asRotation();
    }

    @Override
    public float getSeatHeight(BlockState state) {
        return 0.55F;
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }
}
