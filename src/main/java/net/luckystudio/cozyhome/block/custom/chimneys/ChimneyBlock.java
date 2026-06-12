package net.luckystudio.cozyhome.block.custom.chimneys;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalWithExtraConnectionBlock;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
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

import java.util.ArrayList;
import java.util.List;

public class ChimneyBlock extends BlockWithEntity {
    public static final MapCodec<ChimneyBlock> CODEC = createCodec(ChimneyBlock::new);
    public static final EnumProperty<VerticalWithExtraConnectionBlock> STACKABLE_BLOCK = ModProperties.VERTICAL_WITH_EXTRA_CONNECTION;
    public static final BooleanProperty LIT = Properties.LIT;

    public static final VoxelShape SINGLE = Block.createCuboidShape(0, 0, 0, 16, 16, 16);
    public static final VoxelShape TOP = VoxelShapes.union(
            Block.createCuboidShape(0,4,0,16,16,16),
            Block.createCuboidShape(2, 0, 2, 14, 4, 14));
    public static final VoxelShape MIDDLE = Block.createCuboidShape(2, 0, 2, 14, 16, 14);
    public static final VoxelShape EXTRA = Block.createCuboidShape(0, 0, 0, 16, 16, 16);
    public static final VoxelShape BOTTOM = VoxelShapes.union(
            Block.createCuboidShape(2,4,2,14,16,14),
            Block.createCuboidShape(0, 0, 0, 16, 4, 16));

    @Override
    public MapCodec<? extends ChimneyBlock> getCodec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ChimneyBlockEntity(pos, state);
    }

    public ChimneyBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.HEAD)
                .with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(STACKABLE_BLOCK, LIT);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(STACKABLE_BLOCK)) {
            case SINGLE -> SINGLE;
            case HEAD -> TOP;
            case MIDDLE -> MIDDLE;
            case EXTENDED -> EXTRA;
            case TAIL -> BOTTOM;
        };
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        World world = ctx.getWorld();
        boolean lit = false;

        if (world.getBlockState(pos.down()).isOf(this)) {
            lit = world.getBlockState(pos.down()).get(LIT);
        } else if (world.getBlockState(pos.up()).isOf(this)) {
            lit = world.getBlockState(pos.up()).get(LIT);
        }

        return this.getDefaultState()
                .with(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.SINGLE)
                .with(LIT, lit);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        BlockPos relativeHeadBlockPos = pos.up();
        BlockPos relativeTailBlockPos = pos.down();

        BlockState relativeHeadBlock = world.getBlockState(relativeHeadBlockPos);
        BlockState relativeTailBlock = world.getBlockState(relativeTailBlockPos);

        // Count how many horizontal sides are solid
        int horizontalSides = 0;
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockState sideState = world.getBlockState(pos.offset(dir));
            if (sideState.getBlock() != Blocks.AIR) {
                horizontalSides++;
            }
        }

        VerticalWithExtraConnectionBlock LinearConnectionBlockType = getLinearConnectionBlockType(state, relativeHeadBlock, relativeTailBlock, horizontalSides);

        return state.with(STACKABLE_BLOCK, LinearConnectionBlockType);
    }

    private VerticalWithExtraConnectionBlock getLinearConnectionBlockType(BlockState state, BlockState relativeHeadBlock, BlockState relativeBlockTail , int sides) {
        boolean isHeadBlockConnected = relativeHeadBlock.isOf(state.getBlock());
        boolean isTailBlockConnected = relativeBlockTail.isOf(state.getBlock());

        if (sides >= 3 && isTailBlockConnected) return VerticalWithExtraConnectionBlock.EXTENDED;
        if (isHeadBlockConnected && isTailBlockConnected) return VerticalWithExtraConnectionBlock.MIDDLE;
        if (isHeadBlockConnected) return VerticalWithExtraConnectionBlock.TAIL;
        if (isTailBlockConnected) return VerticalWithExtraConnectionBlock.HEAD;
        return VerticalWithExtraConnectionBlock.SINGLE;
    }


    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        // In 1.21.1, empty-hand clicks can still arrive here with ItemStack.EMPTY.
        // Toggle only for that empty-stack path; skip the block interaction for held items so blocks/items can be used normally.
        if (stack.isEmpty()) {
            return toggleSmoke(world, pos, state, player);
        }

        return ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        // Fallback for interaction paths that call the default block interaction directly.
        // Do not toggle while the player is holding an item/block in either hand.
        if (!player.getStackInHand(Hand.MAIN_HAND).isEmpty() || !player.getStackInHand(Hand.OFF_HAND).isEmpty()) {
            return ActionResult.PASS;
        }

        toggleSmoke(world, pos, state, player);
        return ActionResult.SUCCESS;
    }

    private ItemActionResult toggleSmoke(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient) {
            boolean lit = !state.get(LIT);
            for (BlockPos chimneyPos : getConnectedChimneyPositions(world, pos, state.getBlock())) {
                BlockState chimneyState = world.getBlockState(chimneyPos);
                world.setBlockState(chimneyPos, chimneyState.with(LIT, lit), Block.NOTIFY_ALL);
            }

            // Use null as the source player so the clicking player hears it too.
            // The lever only has one click sound event, so use pitch to distinguish on/off.
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.6F, lit ? 0.85F : 0.55F);
        }

        return ItemActionResult.SUCCESS;
    }

    private List<BlockPos> getConnectedChimneyPositions(WorldAccess world, BlockPos pos, Block block) {
        List<BlockPos> positions = new ArrayList<>();

        for (int i = 0; i <= 17; i++) {
            BlockPos chimneyPos = pos.up(i);
            if (!world.getBlockState(chimneyPos).isOf(block)) {
                break;
            }
            positions.add(chimneyPos);
        }

        for (int i = 1; i <= 17; i++) {
            BlockPos chimneyPos = pos.down(i);
            if (!world.getBlockState(chimneyPos).isOf(block)) {
                break;
            }
            positions.add(chimneyPos);
        }

        return positions;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(ScreenTexts.EMPTY);
        tooltip.add(Text.translatable("tooltip.cozyhome.interact_with_empty_hand").formatted(Formatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Text.translatable("tooltip.cozyhome.toggle_smoke")));
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        boolean shouldSmoke = state.get(LIT) && (
                state.get(STACKABLE_BLOCK) == VerticalWithExtraConnectionBlock.HEAD
                        || state.get(STACKABLE_BLOCK) == VerticalWithExtraConnectionBlock.SINGLE
        );
        return world.isClient && shouldSmoke ? validateTicker(type, ModBlockEntityTypes.CHIMNEY_BLOCK_ENTITY, ChimneyBlockEntity::clientTick) : null;
    }
}
