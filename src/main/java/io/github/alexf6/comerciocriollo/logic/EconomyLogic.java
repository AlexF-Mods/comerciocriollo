package io.github.alexf6.comerciocriollo.logic;

/**
 * Reglas puras de cálculo económico para el intercambio de pesos colombianos
 * y los descuentos comerciales del Sombrero Vueltiao.
 */
public final class EconomyLogic {

    /** Ticks entre reposiciones: medio día de Minecraft, el ritmo de un aldeano. */
    public static final long RESTOCK_INTERVAL_TICKS = 12_000L;

    private EconomyLogic() {
    }

    /**
     * Indica si ya toca reponer existencias. Los tiempos son ticks de juego; si el reloj retrocede
     * (mundo restaurado o copiado) repone, para que nadie quede agotado para siempre. O(1).
     */
    public static boolean isRestockDue(long lastRestockTick, long nowTick) {
        return nowTick < lastRestockTick || nowTick - lastRestockTick >= RESTOCK_INTERVAL_TICKS;
    }

    /**
     * Calcula el precio en esmeraldas o pesos aplicando el descuento del Sombrero Vueltiao.
     */
    public static int computeDiscountedTradeCost(int baseCost, boolean wearingVueltiao) {
        int safeBase = Math.max(1, baseCost);
        if (!wearingVueltiao || safeBase == 1) {
            return safeBase;
        }
        return Math.max(1, (int) Math.floor(safeBase * 0.75));
    }

    /**
     * Calcula cuántos pesos colombianos recibe el jugador al cambiar esmeraldas.
     */
    public static int emeraldsToPesos(int emeraldCount, int pesosPerEmerald) {
        return Math.max(1, emeraldCount) * Math.max(1, pesosPerEmerald);
    }
}
