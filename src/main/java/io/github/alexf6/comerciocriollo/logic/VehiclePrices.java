package io.github.alexf6.comerciocriollo.logic;

import java.util.List;

/**
 * Precio en pesos de los vehículos y las mejoras de {@code garage}, del más barato al más caro. Comprarlos es un
 * atajo: las recetas siguen disponibles.
 */
public final class VehiclePrices {

    /** Tope de un vehículo: una pila, que cabe en una sola casilla de la pantalla de comercio. */
    public static final int MAX_PRICE = 64;
    /** Tope de una mejora: dos pilas, las dos casillas de pago. */
    public static final int MAX_UPGRADE_PRICE = 128;

    /** {@code item} es la ruta del ítem dentro de {@code garage}. */
    public record Price(String item, int pesos) {
    }

    public static final List<Price> ALL = List.of(
            new Price("bicicleta", 12),
            new Price("motorcycle", 36),
            new Price("motocarro", 40),
            new Price("chalupa", 44),
            new Price("twingo", 48),
            new Price("motocarguero", 52),
            new Price("taxi", 54),
            new Price("car", 56),
            new Price("buseta", 60),
            new Price("chiva", MAX_PRICE)
    );

    /** Son la compra grande de quien ya tiene vehículo: las cuatro cuestan más que cualquiera de ellos. */
    public static final List<Price> UPGRADES = List.of(
            new Price("tanque_grande", 48),
            new Price("llantas_taco", 64),
            new Price("baul_ampliado", 88),
            new Price("motor_reforzado", MAX_UPGRADE_PRICE)
    );

    private VehiclePrices() {
    }
}
