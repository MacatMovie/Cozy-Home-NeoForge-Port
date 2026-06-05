package net.luckystudio.cozyhome.registry;

import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.function.Supplier;

public final class ModRegistries {
    private ModRegistries() {}

    public record Entry<T>(String name, T value) {}

    public static final class LazyEntry<T> {
        private final String name;
        private final Supplier<? extends T> supplier;
        private T value;

        public LazyEntry(String name, Supplier<? extends T> supplier) {
            this.name = name;
            this.supplier = supplier;
        }

        public String name() {
            return name;
        }

        public T value() {
            if (value == null) {
                value = supplier.get();
            }
            return value;
        }
    }

    public static <T> T queue(List<Entry<T>> entries, String name, T value) {
        entries.add(new Entry<>(name, value));
        return value;
    }

    public static <T> LazyEntry<T> queueLazy(List<LazyEntry<T>> entries, String name, Supplier<? extends T> supplier) {
        LazyEntry<T> entry = new LazyEntry<>(name, supplier);
        entries.add(entry);
        return entry;
    }

    public static <T> void registerAll(RegisterEvent event, RegistryKey<? extends Registry<T>> registryKey, List<Entry<T>> entries) {
        event.register(registryKey, helper -> {
            for (Entry<T> entry : entries) {
                helper.register(CozyHome.id(entry.name()), entry.value());
            }
        });
    }

    public static <T> void registerAllLazy(RegisterEvent event, RegistryKey<? extends Registry<T>> registryKey, List<LazyEntry<T>> entries) {
        event.register(registryKey, helper -> {
            for (LazyEntry<T> entry : entries) {
                helper.register(CozyHome.id(entry.name()), entry.value());
            }
        });
    }
}
