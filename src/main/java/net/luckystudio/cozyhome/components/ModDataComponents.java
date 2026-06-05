package net.luckystudio.cozyhome.components;

import com.mojang.serialization.Codec;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.registry.RegistryKeys;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.component.ComponentType;

import java.util.function.UnaryOperator;

public class ModDataComponents {

    private static final List<ModRegistries.Entry<ComponentType<?>>> COMPONENTS = new ArrayList<>();

    public static final ComponentType<Float> YAW = register("yaw", builder ->
            builder.codec(Codec.FLOAT));
    public static final ComponentType<Float> PITCH = register("pitch", builder ->
            builder.codec(Codec.FLOAT));

    public static <T> ComponentType<T> register(String path, UnaryOperator<ComponentType.Builder<T>> builderOperator) {
        ComponentType<T> component = builderOperator.apply(ComponentType.<T>builder()).build();
        COMPONENTS.add(new ModRegistries.Entry<>(path, component));
        return component;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegister(RegisterEvent event) {
        ModRegistries.registerAll(event, RegistryKeys.DATA_COMPONENT_TYPE, (List) COMPONENTS);
    }

    public static void registerModDataComponents() {
        CozyHome.LOGGER.info("Registering Mod Data Components for " + CozyHome.MOD_ID);
    }
}

