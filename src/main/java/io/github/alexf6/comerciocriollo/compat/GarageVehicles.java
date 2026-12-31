package io.github.alexf6.comerciocriollo.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;

/** Vehículos de {@code garage}, reconocidos por su id: el mod no es una dependencia. */
public final class GarageVehicles {

    private static final String GARAGE = "garage";
    private static final String TAXI = "taxi";

    private GarageVehicles() {
    }

    public static boolean isInstalled() {
        return FabricLoader.getInstance().isModLoaded(GARAGE);
    }

    public static boolean isTaxi(Entity entity) {
        return isVehicle(entity) && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(TAXI);
    }

    /** {@code false} también si {@code entity} es {@code null}. */
    public static boolean isVehicle(Entity entity) {
        return entity != null && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals(GARAGE);
    }
}
