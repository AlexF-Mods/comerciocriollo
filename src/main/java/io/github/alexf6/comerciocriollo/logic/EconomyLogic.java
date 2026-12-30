package io.github.alexf6.comerciocriollo.logic;

/**
 * Reglas puras de cálculo económico para el intercambio de pesos colombianos
 * y los descuentos de los comerciantes.
 */
public final class EconomyLogic {

    /** Ticks entre reposiciones: medio día de Minecraft, el ritmo de un aldeano. */
    public static final long RESTOCK_INTERVAL_TICKS = 12_000L;

    private static final int VUELTIAO_PERCENT = 25;

    private EconomyLogic() {
    }

    /**
     * Indica si ya toca reponer existencias. Los tiempos son ticks de juego; si el reloj retrocede
     * (mundo restaurado o copiado) repone, para que nadie quede agotado para siempre. O(1).
     */
    public static boolean isRestockDue(long lastRestockTick, long nowTick) {
        return nowTick < lastRestockTick || nowTick - lastRestockTick >= RESTOCK_INTERVAL_TICKS;
    }

    /** Descuento total, en porcentaje: el del Sombrero Vueltiao se suma al de la confianza del pueblo. */
    public static int discountPercent(boolean wearingVueltiao, ReputationLevel reputation) {
        return (wearingVueltiao ? VUELTIAO_PERCENT : 0) + reputation.discountPercent();
    }

    /** Precio con {@code percent} % de descuento, redondeado a favor del cliente y nunca menor que 1. */
    public static int discountedCost(int baseCost, int percent) {
        int safeBase = Math.max(1, baseCost);
        return Math.max(1, safeBase * (100 - Math.clamp(percent, 0, 100)) / 100);
    }

    /**
     * Calcula cuántos pesos colombianos recibe el jugador al cambiar esmeraldas.
     */
    public static int emeraldsToPesos(int emeraldCount, int pesosPerEmerald) {
        return Math.max(1, emeraldCount) * Math.max(1, pesosPerEmerald);
    }
}
