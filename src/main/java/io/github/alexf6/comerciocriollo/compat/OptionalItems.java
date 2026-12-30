package io.github.alexf6.comerciocriollo.compat;

import io.github.alexf6.comerciocriollo.ComercioCriolloConfig;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Ítems de los mods hermanos que los comerciantes venden solo si están instalados. Se buscan por id en el registro,
 * así que ninguno es una dependencia.
 */
public final class OptionalItems {

    private OptionalItems() {
    }

    /** Comida de {@code gastronomia}; vacío si no está instalado o si la integración está desactivada. */
    public static Optional<Item> food(String path) {
        return ComercioCriolloConfig.get().enableGastronomiaIntegration() ? find("gastronomia", path) : Optional.empty();
    }

    /** Material de {@code faunacriolla}; vacío si no está instalado. */
    public static Optional<Item> fauna(String path) {
        return find("faunacriolla", path);
    }

    private static Optional<Item> find(String namespace, String path) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(namespace, path));
    }
}
