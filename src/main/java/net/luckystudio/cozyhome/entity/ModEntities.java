package net.luckystudio.cozyhome.entity;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.registry.RegistryKeys;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;

public class ModEntities {

    private static final List<ModRegistries.Entry<EntityType<?>>> ENTITY_TYPES = new ArrayList<>();
    public static final EntityType<SeatEntity> SEAT_ENTITY = register("seat", EntityType.Builder.create(SeatEntity::new, SpawnGroup.MISC).dimensions(1f, 1f).build(CozyHome.id("seat").toString()));

    private static <T extends EntityType<?>> T register(String name, T entityType) {
        ENTITY_TYPES.add(new ModRegistries.Entry<>(name, entityType));
        return entityType;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegister(RegisterEvent event) {
        ModRegistries.registerAll(event, RegistryKeys.ENTITY_TYPE, (List) ENTITY_TYPES);
    }

    public static void registerModEntities() {
        CozyHome.LOGGER.info("Registering entities for " + CozyHome.MOD_ID);
    }
}
