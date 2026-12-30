package io.github.alexf6.comerciocriollo.logic;

import java.util.List;

/**
 * Precio en pesos de cada vehículo de {@code garage}, del más barato al más caro. Comprarlo es un atajo: la receta
 * sigue disponible.
 */
public final class VehiclePrices {

    /** Un pago ocupa una sola casilla de la pantalla de comercio, así que no cabe más que una pila. */
    public static final int MAX_PRICE = 64;

    /** {@code vehicle} es la ruta del ítem dentro de {@code garage}. */
    public record Price(String vehicle, int pesos) {
    }

    public static final List<Price> ALL = List.of(
            new Price("motorcycle", 36),
            new Price("motocarro", 40),
            new Price("chalupa", 44),
            new Price("twingo", 48),
            new Price("motocarguero", 52),
            new Price("car", 56),
            new Price("chiva", MAX_PRICE)
    );

    private VehiclePrices() {
    }
}
