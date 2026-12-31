package io.github.alexf6.comerciocriollo.logic;

import java.util.Arrays;
import java.util.SplittableRandom;

/** Reglas puras del tablero de encargos: qué toca cada día y cuánto vale una entrega. */
public final class JobLogic {

    public static final long TICKS_PER_DAY = 24_000L;

    /** Distancia mínima, en bloques, entre el tablero de origen y el de entrega. */
    public static final int MIN_DELIVERY_DISTANCE = 300;
    /**
     * Lado, en bloques, de las zonas que comparten encargos. Su diagonal es menor que {@link #MIN_DELIVERY_DISTANCE},
     * así que nunca se cobra una entrega dentro de la misma zona.
     */
    public static final int AREA_SIZE = 192;
    /** Pesos que se dejan al recoger un paquete; el pago de cualquier entrega válida los supera. */
    public static final int DEPOSIT = 4;
    public static final int MAX_DELIVERY_PAY = 40;

    /** Pesos que se dejan por cada guacal; hasta el viaje más corto paga más. */
    public static final int CRATE_DEPOSIT = 1;
    public static final int MAX_CRATE_PAY = 7;

    /** Lo que espera un viajero desde que se toma su tiquete: tres días de Minecraft. */
    public static final long TRAVELER_PATIENCE_TICKS = 3 * TICKS_PER_DAY;
    /** Distancia máxima, en bloques, entre el viajero y el tablero donde se cobra: el vehículo no cabe en la plaza. */
    public static final int TRAVELER_ARRIVAL_RADIUS = 32;

    private static final int BASE_DELIVERY_PAY = 8;
    private static final int BLOCKS_PER_EXTRA_PESO = 50;
    private static final int BASE_CRATE_PAY = 3;
    private static final int BLOCKS_PER_EXTRA_CRATE_PESO = 350;

    private JobLogic() {
    }

    public static long dayOf(long gameTicks) {
        return Math.floorDiv(gameTicks, TICKS_PER_DAY);
    }

    /** Pesos por entregar a {@code distance} bloques en línea recta; 0 si está demasiado cerca o no es un número. */
    public static int deliveryPay(double distance) {
        if (!(distance >= MIN_DELIVERY_DISTANCE)) {
            return 0;
        }
        double pay = BASE_DELIVERY_PAY + Math.floor((distance - MIN_DELIVERY_DISTANCE) / BLOCKS_PER_EXTRA_PESO);
        return (int) Math.min(MAX_DELIVERY_PAY, pay);
    }

    /** Pesos por llevar a un viajero a {@code distance} bloques: una vez y media lo de un paquete. */
    public static int passengerPay(double distance) {
        return deliveryPay(distance) * 3 / 2;
    }

    /** Pesos por llevar a un viajero en taxi: un cuarto más que en otro vehículo. */
    public static int taxiPay(double distance) {
        return passengerPay(distance) * 5 / 4;
    }

    /** Pesos por cada guacal llevado a {@code distance} bloques; 0 si está demasiado cerca o no es un número. */
    public static int cratePay(double distance) {
        if (!(distance >= MIN_DELIVERY_DISTANCE)) {
            return 0;
        }
        double pay = BASE_CRATE_PAY + Math.floor((distance - MIN_DELIVERY_DISTANCE) / BLOCKS_PER_EXTRA_CRATE_PESO);
        return (int) Math.min(MAX_CRATE_PAY, pay);
    }

    /** Clave de la zona que contiene la columna ({@code x}, {@code z}), en bloques. */
    public static long areaOf(int x, int z) {
        return (long) Math.floorDiv(x, AREA_SIZE) << 32 | Math.floorDiv(z, AREA_SIZE) & 0xFFFFFFFFL;
    }

    /** Semilla estable de una zona en un día: recargar el mundo o cambiar el tablero no cambia los encargos. */
    public static long seed(long day, long area) {
        return day * 0x9E3779B97F4A7C15L ^ area;
    }

    /** Elige hasta {@code count} índices distintos de {@code [0, size)}. O(size). */
    public static int[] pick(long seed, int size, int count) {
        int[] indices = new int[Math.max(0, size)];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }
        int picked = Math.clamp(count, 0, indices.length);
        SplittableRandom random = new SplittableRandom(seed);
        for (int i = 0; i < picked; i++) {
            int j = random.nextInt(i, indices.length);
            int swap = indices[i];
            indices[i] = indices[j];
            indices[j] = swap;
        }
        return Arrays.copyOf(indices, picked);
    }
}
