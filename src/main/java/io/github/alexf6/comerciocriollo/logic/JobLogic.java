package io.github.alexf6.comerciocriollo.logic;

import java.util.Arrays;
import java.util.SplittableRandom;

/** Reglas puras del tablero de encargos: qué toca cada día y cuánto vale una entrega. */
public final class JobLogic {

    public static final long TICKS_PER_DAY = 24_000L;

    /** Distancia mínima, en bloques, entre el tablero de origen y el de entrega. */
    public static final int MIN_DELIVERY_DISTANCE = 300;
    /** Pesos que se dejan al recoger un paquete; el pago de cualquier entrega válida los supera. */
    public static final int DEPOSIT = 4;
    public static final int MAX_DELIVERY_PAY = 40;

    private static final int BASE_DELIVERY_PAY = 8;
    private static final int BLOCKS_PER_EXTRA_PESO = 50;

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

    /** Semilla estable de un tablero en un día: recargar el mundo no cambia los encargos. */
    public static long seed(long day, long packedPos) {
        return day * 0x9E3779B97F4A7C15L ^ packedPos;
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
