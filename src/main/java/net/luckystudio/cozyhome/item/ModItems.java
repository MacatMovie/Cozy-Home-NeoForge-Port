package net.luckystudio.cozyhome.item;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.item.custom.DyeableCushionItem;
import net.luckystudio.cozyhome.item.custom.PaintBrushItem;
import net.minecraft.item.BannerPatternItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.BannerPatternTags;
import net.minecraft.util.Rarity;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.registry.RegistryKeys;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModItems {

    private static final List<ModRegistries.LazyEntry<Item>> ITEMS = new ArrayList<>();
    private static boolean queued = false;

    // Register Items Here. These are assigned during the NeoForge item registry event.
    public static Item PAINT_BRUSH;
    public static Item CUSHION;
    public static Item HAY_CUSHION;
    public static Item TRADER_CUSHION;

    private static void queueItems() {
        if (queued) return;
        queued = true;

        registerItem("paint_brush", () -> PAINT_BRUSH = new PaintBrushItem(new Item.Settings()));
        registerItem("cushion", () -> CUSHION = new DyeableCushionItem(new Item.Settings()));
        registerItem("hay_cushion", () -> HAY_CUSHION = new CushionItem(new Item.Settings()));
        registerItem("trader_cushion", () -> TRADER_CUSHION = new CushionItem(new Item.Settings().rarity(Rarity.UNCOMMON)));
    }

    // Helper Method to register items lazily so Item objects are not constructed after registries freeze.
    private static void registerItem(String name, Supplier<? extends Item> supplier) {
        ModRegistries.queueLazy(ITEMS, name, supplier);
    }

    public static void onRegister(RegisterEvent event) {
        queueItems();
        ModRegistries.registerAllLazy(event, RegistryKeys.ITEM, ITEMS);
    }

    public static void registerModItems() {
        CozyHome.LOGGER.info("Registering Mod Items for " + CozyHome.MOD_ID);
    }
}
