package io.github.alexf6.comerciocriollo.logic;

import java.util.List;

/**
 * Pedidos que puede publicar un tablero. No incluye nada que vendan los comerciantes: se podría comprar y revender
 * sin trabajar. Los de mods que no estén instalados se ignoran.
 */
public final class SupplyJobs {

    /** Entregar {@code count} unidades de {@code item} (id completo) a cambio de {@code pesos}. */
    public record Supply(String item, int count, int pesos) {
    }

    public static final List<Supply> ALL = List.of(
            new Supply("minecraft:potato", 24, 14),
            new Supply("minecraft:carrot", 24, 14),
            new Supply("minecraft:beetroot", 16, 12),
            new Supply("minecraft:pumpkin", 12, 14),
            new Supply("minecraft:egg", 12, 10),
            new Supply("minecraft:leather", 6, 12),
            new Supply("minecraft:honeycomb", 6, 12),
            new Supply("minecraft:salmon", 12, 14),
            new Supply("minecraft:white_wool", 12, 12),
            new Supply("minecraft:oak_log", 32, 14),
            new Supply("minecraft:clay_ball", 32, 12),
            new Supply("gastronomia:coffee_cherry", 16, 14),
            new Supply("gastronomia:chili_pepper", 16, 14),
            new Supply("gastronomia:aguapanela_caliente", 3, 12),
            new Supply("gastronomia:caldo_costilla", 2, 16),
            new Supply("gastronomia:ajiaco", 2, 20),
            new Supply("gastronomia:sancocho", 2, 20),
            new Supply("gastronomia:bandeja_paisa", 2, 22)
    );

    private SupplyJobs() {
    }
}
