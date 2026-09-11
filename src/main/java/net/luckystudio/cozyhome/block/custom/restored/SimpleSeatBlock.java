package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class SimpleSeatBlock extends SimpleHorizontalBlock implements SeatBlock {
    public static final MapCodec<SimpleSeatBlock> CODEC = createCodec(settings -> new SimpleSeatBlock(0.5F, settings));
    public static final BooleanProperty TRIGGERED = Properties.TRIGGERED;
    private static final VoxelShape STUMP_SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);
    private final float seatHeight;

    public SimpleSeatBlock(float seatHeight, Settings settings) {
        super(settings);
        this.seatHeight = seatHeight;
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, net.minecraft.util.math.Direction.NORTH)
                .with(TRIGGERED, false));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(TRIGGERED);
    }


    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return STUMP_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return STUMP_SHAPE;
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
        return seatHeight;
    }
}
