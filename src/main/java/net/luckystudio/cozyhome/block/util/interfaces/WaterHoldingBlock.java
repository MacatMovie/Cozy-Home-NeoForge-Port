package net.luckystudio.cozyhome.block.util.interfaces;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsage;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

public interface WaterHoldingBlock {

    float getLiquidLevelHeight(BlockState state);

    List<Direction> getDirectionsToPull(BlockState state);

    List<BlockPos> getPositionsToPull(BlockState state, World world, BlockPos pos);

    default BlockPos pullingPos(BlockState state, World world, BlockPos pos) {
        for (BlockPos pullPos : getPositionsToPull(state, world, pos)) {
            BlockState pullState = world.getBlockState(pullPos);
            if (isValidLiquidSource(pullState, world)) {
                return pullPos;
            }
        }
        return null;
    }

    static boolean isValidLiquidSource(BlockState state, World world) {
        return ModLiquidCompat.isValidLiquidSource(state, world);
    }

    boolean isFull(BlockState state);

    default void setTriggered(BlockState state, World world, BlockPos pos, boolean triggered) {
        world.setBlockState(pos, state.with(Properties.TRIGGERED, triggered), Block.NOTIFY_ALL);
    }

    void addLiquid(BlockState state, World world, BlockPos pos, BlockState pullState, BlockPos pullPos);

    void removeLiquid(BlockState state, World world, BlockPos pos);

    static boolean trySoup(Item item, World world, BlockPos pos, PlayerEntity player, Hand hand, ContainsBlock contents) {
        Identifier id = Registries.ITEM.getId(item); // or BuiltInRegistries.ITEM.getId(item) in newer versions

        boolean isSupplementariesSoup = id.toString().equals("supplementaries:soap");
        if (isSupplementariesSoup) {
            if (world.getBlockEntity(pos) instanceof AbstractWaterHoldingBlockEntity blockEntity && contents == ContainsBlock.WATER) {
                blockEntity.soupTime = blockEntity.soupTime + 200;
                ItemUsage.consumeHeldItem(world, player, hand);
                return true;
            } else {
                player.sendMessage(Text.translatable("message.cozyhome.needs_liquid"), true);
            }
        }
        return false;
    }

    static ItemActionResult toggleSwitch(BlockState state, World world, BlockPos pos, PlayerEntity player) {
        if (!(state.getBlock() instanceof WaterHoldingBlock waterHoldingBlock)) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!player.isSneaking()) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        boolean newTriggered = !state.get(Properties.TRIGGERED);
        waterHoldingBlock.setTriggered(state, world, pos, newTriggered);

        if (newTriggered) {
            player.sendMessage(Text.translatable(
                    waterHoldingBlock.pullingPos(state, world, pos) == null
                            ? "message.cozyhome.needs_liquid_source_nearby"
                            : "message.cozyhome.liquid_flow_on"
            ), true);
        } else {
            player.sendMessage(Text.translatable("message.cozyhome.liquid_flow_off"), true);
        }
        return ItemActionResult.SUCCESS;
    }
}