package net.luckystudio.cozyhome.screen;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterScreenHandler;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerScreenHandler;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

public class ModScreenHandlers {
    private static final List<ModRegistries.Entry<ScreenHandlerType<?>>> SCREEN_HANDLERS = new ArrayList<>();

    public static final ScreenHandlerType<StorageCounterScreenHandler> STORAGE_COUNTER_SCREEN_HANDLER = register(
            "storage_counter", new ScreenHandlerType<>(StorageCounterScreenHandler::new, FeatureSet.empty()));

    public static final ScreenHandlerType<DrawerScreenHandler> DRAWER_SCREEN_HANDLER = register(
            "drawer", new ScreenHandlerType<>(DrawerScreenHandler::new, FeatureSet.empty()));

    private static <T extends ScreenHandlerType<?>> T register(String name, T screenHandlerType) {
        SCREEN_HANDLERS.add(new ModRegistries.Entry<>(name, screenHandlerType));
        return screenHandlerType;
    }

    public static void onRegister(RegisterEvent event) {
        ModRegistries.registerAll(event, RegistryKeys.SCREEN_HANDLER, SCREEN_HANDLERS);
    }

    public static void registerScreenHandlers() {
        CozyHome.LOGGER.info("Registering screen handlers for " + CozyHome.MOD_ID);
    }
}
