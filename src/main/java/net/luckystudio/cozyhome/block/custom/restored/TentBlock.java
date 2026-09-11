package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TentBlock extends SimpleHorizontalBlock implements BlockEntityProvider, Waterloggable {
    public static final MapCodec<TentBlock> CODEC = createCodec(TentBlock::new);
    public static final BooleanProperty OPEN = Properties.OPEN;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    /** Hidden render-refresh bit. Toggling it forces the tinted baked model to rebuild. */
    public static final BooleanProperty COLOR_REFRESH = BooleanProperty.of("color_refresh");

    public TentBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, net.minecraft.util.math.Direction.NORTH)
                .with(OPEN, false)
                .with(WATERLOGGED, false)
                .with(COLOR_REFRESH, false));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(OPEN, WATERLOGGED, COLOR_REFRESH);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        FluidState fluid = ctx.getWorld().getFluidState(ctx.getBlockPos());
        return super.getPlacementState(ctx)
                .with(OPEN, false)
                .with(WATERLOGGED, fluid.getFluid() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (world.getBlockEntity(pos) instanceof TentBlockEntity tent) {
            int color = DyedColorComponent.getColor(stack, -393218);
            tent.setComponents(ComponentMap.builder()
                    .add(DataComponentTypes.DYED_COLOR, new DyedColorComponent(color, false))
                    .build());
            tent.syncColorUpdate();
        }
        super.onPlaced(world, pos, state, placer, stack);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof TentBlockEntity tent && stack.getItem() instanceof DyeItem dye) {
            int oldColor = ModColorHandler.getBlockColor(tent, -393218);
            int newColor = ColorHelper.Argb.fullAlpha(dye.getColor().getEntityColor());
            if (oldColor == newColor) {
                player.sendMessage(Text.translatable("message.cozyhome.same_color"), true);
                return ItemActionResult.SUCCESS;
            }
            if (!world.isClient) {
                tent.setComponents(ComponentMap.builder()
                        .add(DataComponentTypes.DYED_COLOR, new DyedColorComponent(newColor, false))
                        .build());
                stack.decrementUnlessCreative(1, player);
                tent.syncColorUpdate();
            }
            return ItemActionResult.SUCCESS;
        }
        // Only an empty-hand interaction should open or close the tent.
        // Held items may still perform their own use behaviour, but must not fall
        // through to the block's empty-hand toggle.
        return ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            world.setBlockState(pos, state.cycle(OPEN), Block.NOTIFY_ALL);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        // The colour component packet is sent before this tick is queued. By
        // toggling a hidden state bit two ticks later, the client rebuilds the
        // tent using the new colour instead of the previous one.
        if (world.getBlockEntity(pos) instanceof TentBlockEntity) {
            world.setBlockState(pos, state.cycle(COLOR_REFRESH), Block.NOTIFY_ALL);
            world.getChunkManager().markForUpdate(pos);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.cozyhome.dyeable").formatted(Formatting.GRAY));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new TentBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
}
