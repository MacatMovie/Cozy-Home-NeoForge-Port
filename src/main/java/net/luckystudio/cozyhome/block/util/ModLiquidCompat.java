package net.luckystudio.cozyhome.block.util;

import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public final class ModLiquidCompat {
    private ModLiquidCompat() {}

    private static Identifier id(String namespace, String path) {
        return Identifier.of(namespace, path);
    }

    public static ContainsBlock getLiquidFromBucket(Item item) {
        if (item == Items.WATER_BUCKET) return ContainsBlock.WATER;
        if (item == Items.LAVA_BUCKET) return ContainsBlock.LAVA;

        String itemId = Registries.ITEM.getId(item).toString();
        if (itemId.equals("create:honey_bucket")) return ContainsBlock.HONEY;
        if (itemId.equals("create:chocolate_bucket")) return ContainsBlock.CHOCOLATE;
        return ContainsBlock.NONE;
    }

    public static boolean isFilledLiquidBucket(Item item) {
        return getLiquidFromBucket(item) != ContainsBlock.NONE;
    }

    public static ItemStack getFilledBucket(ContainsBlock contents) {
        return switch (contents) {
            case WATER -> new ItemStack(Items.WATER_BUCKET);
            case LAVA -> new ItemStack(Items.LAVA_BUCKET);
            case HONEY -> createBucketStack("honey_bucket");
            case CHOCOLATE -> createBucketStack("chocolate_bucket");
            default -> ItemStack.EMPTY;
        };
    }

    private static ItemStack createBucketStack(String path) {
        Item item = Registries.ITEM.get(id("create", path));
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static SoundEvent getBucketFillSound(ContainsBlock contents) {
        return contents == ContainsBlock.LAVA ? SoundEvents.ITEM_BUCKET_FILL_LAVA : SoundEvents.ITEM_BUCKET_FILL;
    }

    public static SoundEvent getBucketEmptySound(ContainsBlock contents) {
        return contents == ContainsBlock.LAVA ? SoundEvents.ITEM_BUCKET_EMPTY_LAVA : SoundEvents.ITEM_BUCKET_EMPTY;
    }

    public static ContainsBlock getLiquidFromSource(BlockState state) {
        if (state.getFluidState().isIn(FluidTags.WATER)
                || state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED)
                || state.getBlock() == Blocks.WATER_CAULDRON) {
            return ContainsBlock.WATER;
        }
        if (state.getFluidState().isIn(FluidTags.LAVA) || state.getBlock() == Blocks.LAVA_CAULDRON) {
            return ContainsBlock.LAVA;
        }
        return getCreateLiquidFromFluid(state.getFluidState().getFluid());
    }

    public static ContainsBlock getCreateLiquidFromSource(BlockState state) {
        return getCreateLiquidFromFluid(state.getFluidState().getFluid());
    }

    private static ContainsBlock getCreateLiquidFromFluid(Fluid fluid) {
        String fluidId = Registries.FLUID.getId(fluid).toString();
        if (fluidId.equals("create:honey") || fluidId.equals("create:flowing_honey")) return ContainsBlock.HONEY;
        if (fluidId.equals("create:chocolate") || fluidId.equals("create:flowing_chocolate")) return ContainsBlock.CHOCOLATE;
        return ContainsBlock.NONE;
    }

    public static boolean isValidLiquidSource(BlockState state) {
        return isValidLiquidSource(state, null);
    }

    /**
     * Water can keep the old forgiving behavior because vanilla water can renew itself.
     * Lava/honey/chocolate are treated as finite liquids for sinks and bathtubs, so
     * they must be actual source blocks. The only exception is lava when the vanilla
     * lavaSourceConversion gamerule is enabled.
     */
    public static boolean isValidLiquidSource(BlockState state, World world) {
        ContainsBlock contents = getLiquidFromSource(state);
        if (contents == ContainsBlock.NONE) return false;
        if (contents == ContainsBlock.WATER) return true;
        if (contents == ContainsBlock.LAVA) {
            if (state.getBlock() == Blocks.LAVA_CAULDRON) return true;
            return state.getFluidState().isStill() || isLavaSourceConversionEnabled(world);
        }
        if (contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE) {
            Fluid fluid = state.getFluidState().getFluid();
            return fluid != Fluids.EMPTY && state.getFluidState().isStill();
        }
        return false;
    }

    private static boolean isLavaSourceConversionEnabled(World world) {
        return world != null && world.getGameRules().getBoolean(GameRules.LAVA_SOURCE_CONVERSION);
    }

    public static boolean shouldConsumeSourceBlock(ContainsBlock contents) {
        return contents == ContainsBlock.LAVA || contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE;
    }

    public static boolean fillsSinkImmediately(ContainsBlock contents) {
        return contents == ContainsBlock.LAVA || contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE;
    }

    public static boolean canUseVanillaCauldron(ContainsBlock contents) {
        return contents == ContainsBlock.WATER || contents == ContainsBlock.LAVA;
    }

    /**
     * ITEM particles render much smaller than BLOCK particles while still respecting
     * velocity/gravity, which makes honey/chocolate droplets look closer to liquid spray
     * without going back to the invisible/floaty FALLING_DUST route.
     */
    public static ItemStack getSmallVisibleLiquidParticleStack(ContainsBlock contents) {
        if (contents == ContainsBlock.HONEY) {
            return new ItemStack(Blocks.HONEY_BLOCK);
        }
        if (contents == ContainsBlock.CHOCOLATE) {
            return new ItemStack(Blocks.RED_TERRACOTTA);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Some fluid/transparent block states do not expose a usable sprite for FALLING_DUST,
     * which makes the particle packet valid but invisible. Use solid vanilla blocks with
     * close colors for small visible honey/chocolate droplets while keeping the actual
     * liquid models/textures tied to Create.
     */
    public static BlockState getVisibleLiquidParticleState(ContainsBlock contents) {
        if (contents == ContainsBlock.HONEY) {
            return Blocks.HONEY_BLOCK.getDefaultState();
        }
        if (contents == ContainsBlock.CHOCOLATE) {
            // Closer to Create chocolate's warm reddish-brown than vanilla brown concrete powder.
            return Blocks.RED_TERRACOTTA.getDefaultState();
        }
        return getSpilledFluidState(contents);
    }

    public static BlockState getSpilledFluidState(ContainsBlock contents) {
        if (contents == ContainsBlock.WATER) {
            return Fluids.FLOWING_WATER.getDefaultState().with(Properties.LEVEL_1_8, 4).getBlockState();
        }
        if (contents == ContainsBlock.LAVA) {
            return Fluids.FLOWING_LAVA.getDefaultState().with(Properties.LEVEL_1_8, 4).getBlockState();
        }
        if (contents == ContainsBlock.HONEY) {
            Block block = Registries.BLOCK.get(id("create", "honey"));
            return block == Blocks.AIR ? Blocks.AIR.getDefaultState() : block.getDefaultState();
        }
        if (contents == ContainsBlock.CHOCOLATE) {
            Block block = Registries.BLOCK.get(id("create", "chocolate"));
            return block == Blocks.AIR ? Blocks.AIR.getDefaultState() : block.getDefaultState();
        }
        return Blocks.AIR.getDefaultState();
    }
}
