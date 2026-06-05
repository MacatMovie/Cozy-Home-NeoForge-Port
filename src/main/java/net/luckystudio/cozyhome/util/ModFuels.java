package net.luckystudio.cozyhome.util;

import net.minecraft.item.ItemConvertible;
import net.luckystudio.cozyhome.block.ModBlocks;

public class ModFuels {
    public static void registerFuels() {
        addFuel(ModBlocks.OAK_TABLE, 300);
        addFuel(ModBlocks.SPRUCE_TABLE, 300);
        addFuel(ModBlocks.BIRCH_TABLE, 300);
        addFuel(ModBlocks.JUNGLE_TABLE, 300);
        addFuel(ModBlocks.ACACIA_TABLE, 300);
        addFuel(ModBlocks.DARK_OAK_TABLE, 300);
        addFuel(ModBlocks.MANGROVE_TABLE, 300);
        addFuel(ModBlocks.CHERRY_TABLE, 300);
        addFuel(ModBlocks.BAMBOO_TABLE, 300);

        addFuel(ModBlocks.OAK_CHAIR, 150);
        addFuel(ModBlocks.SPRUCE_CHAIR, 150);
        addFuel(ModBlocks.BIRCH_CHAIR, 150);
        addFuel(ModBlocks.JUNGLE_CHAIR, 150);
        addFuel(ModBlocks.ACACIA_CHAIR, 150);
        addFuel(ModBlocks.DARK_OAK_CHAIR, 150);
        addFuel(ModBlocks.MANGROVE_CHAIR, 150);
        addFuel(ModBlocks.CHERRY_CHAIR, 150);
        addFuel(ModBlocks.BAMBOO_CHAIR, 150);

        addFuel(ModBlocks.OAK_WALL_CLOCK, 60);
        addFuel(ModBlocks.SPRUCE_WALL_CLOCK, 60);
        addFuel(ModBlocks.BIRCH_WALL_CLOCK, 60);
        addFuel(ModBlocks.JUNGLE_WALL_CLOCK, 60);
        addFuel(ModBlocks.ACACIA_WALL_CLOCK, 60);
        addFuel(ModBlocks.DARK_OAK_WALL_CLOCK, 60);
        addFuel(ModBlocks.MANGROVE_WALL_CLOCK, 60);
        addFuel(ModBlocks.CHERRY_WALL_CLOCK, 60);
        addFuel(ModBlocks.BAMBOO_WALL_CLOCK, 60);

        addFuel(ModBlocks.OAK_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.SPRUCE_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.BIRCH_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.JUNGLE_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.ACACIA_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.DARK_OAK_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.MANGROVE_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.CHERRY_GRANDFATHER_CLOCK, 900);
        addFuel(ModBlocks.BAMBOO_GRANDFATHER_CLOCK, 900);

        addFuel(ModBlocks.OAK_SOFA, 600);
        addFuel(ModBlocks.SPRUCE_SOFA, 600);
        addFuel(ModBlocks.BIRCH_SOFA, 600);
        addFuel(ModBlocks.JUNGLE_SOFA, 600);
        addFuel(ModBlocks.ACACIA_SOFA, 600);
        addFuel(ModBlocks.DARK_OAK_SOFA, 600);
        addFuel(ModBlocks.MANGROVE_SOFA, 600);
        addFuel(ModBlocks.CHERRY_SOFA, 600);
        addFuel(ModBlocks.BAMBOO_SOFA, 600);

        addFuel(ModBlocks.OAK_DESK, 300);
        addFuel(ModBlocks.SPRUCE_DESK, 300);
        addFuel(ModBlocks.BIRCH_DESK, 300);
        addFuel(ModBlocks.JUNGLE_DESK, 300);
        addFuel(ModBlocks.ACACIA_DESK, 300);
        addFuel(ModBlocks.DARK_OAK_DESK, 300);
        addFuel(ModBlocks.MANGROVE_DESK, 300);
        addFuel(ModBlocks.CHERRY_DESK, 300);
        addFuel(ModBlocks.BAMBOO_DESK, 300);

        addFuel(ModBlocks.OAK_DRAWER, 300);
        addFuel(ModBlocks.SPRUCE_DRAWER, 300);
        addFuel(ModBlocks.BIRCH_DRAWER, 300);
        addFuel(ModBlocks.JUNGLE_DRAWER, 300);
        addFuel(ModBlocks.ACACIA_DRAWER, 300);
        addFuel(ModBlocks.DARK_OAK_DRAWER, 300);
        addFuel(ModBlocks.MANGROVE_DRAWER, 300);
        addFuel(ModBlocks.CHERRY_DRAWER, 300);
        addFuel(ModBlocks.BAMBOO_DRAWER, 300);

        addFuel(ModBlocks.OAK_WALL_MIRROR, 100);
        addFuel(ModBlocks.SPRUCE_WALL_MIRROR, 100);
        addFuel(ModBlocks.BIRCH_WALL_MIRROR, 100);
        addFuel(ModBlocks.JUNGLE_WALL_MIRROR, 100);
        addFuel(ModBlocks.ACACIA_WALL_MIRROR, 100);
        addFuel(ModBlocks.DARK_OAK_WALL_MIRROR, 100);
        addFuel(ModBlocks.MANGROVE_WALL_MIRROR, 100);
        addFuel(ModBlocks.CHERRY_WALL_MIRROR, 100);
        addFuel(ModBlocks.BAMBOO_WALL_MIRROR, 100);

        addFuel(ModBlocks.OAK_LARGE_STUMP, 100);
        addFuel(ModBlocks.SPRUCE_LARGE_STUMP, 100);
        addFuel(ModBlocks.BIRCH_LARGE_STUMP, 100);
        addFuel(ModBlocks.JUNGLE_LARGE_STUMP, 100);
        addFuel(ModBlocks.ACACIA_LARGE_STUMP, 100);
        addFuel(ModBlocks.DARK_OAK_LARGE_STUMP, 100);
        addFuel(ModBlocks.MANGROVE_LARGE_STUMP, 100);
        addFuel(ModBlocks.CHERRY_LARGE_STUMP, 100);
        addFuel(ModBlocks.BAMBOO_LARGE_STUMP, 100);
    }

    private static void addFuel(ItemConvertible item, int burnTicks) {
        // TODO: Port to NeoForge furnace fuel burn time event if custom fuel values are needed.
    }
}
