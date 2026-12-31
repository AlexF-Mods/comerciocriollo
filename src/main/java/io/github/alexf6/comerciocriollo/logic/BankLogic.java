package io.github.alexf6.comerciocriollo.logic;

/**
 * Reglas puras de la cuenta del cajero: cuántos pesos se mueven en cada operación. Nunca crean ni pierden pesos: lo
 * que no cabe o no se tiene simplemente no se mueve. Todo es O(1).
 */
public final class BankLogic {

    /** Tope de una cuenta, en pesos. */
    public static final int MAX_BALANCE = 1_000_000;
    /** Importes de los botones; el último mueve todo lo posible. */
    public static final int[] AMOUNTS = {1, 16, 64, Integer.MAX_VALUE};
    /** Botones de ingresar: {@code [0, AMOUNTS.length)}; los de retirar van justo después. */
    public static final int BUTTONS = AMOUNTS.length * 2;

    /** Bits de cada mitad del saldo: el menú sincroniza números de 16 bits con signo. */
    private static final int HALF_BITS = 15;
    private static final int HALF_MASK = (1 << HALF_BITS) - 1;

    private BankLogic() {
    }

    /** Pesos que entran en una cuenta con {@code balance} de quien lleva {@code carried} y pide {@code wanted}. */
    public static int deposit(int balance, int carried, int wanted) {
        return atLeastZero(Math.min(Math.min(wanted, carried), MAX_BALANCE - balance));
    }

    /** Pesos que salen de una cuenta con {@code balance} hacia un inventario donde caben {@code room}. */
    public static int withdraw(int balance, int room, int wanted) {
        return atLeastZero(Math.min(Math.min(wanted, balance), room));
    }

    /**
     * Pesos que pasan de una cuenta a otra. Es todo o nada: si no alcanza el saldo, no cabe en la otra cuenta o la
     * cantidad no es positiva, no se mueve ninguno.
     */
    public static int transfer(int fromBalance, int toBalance, int wanted) {
        return wanted > 0 && wanted <= fromBalance && wanted <= MAX_BALANCE - toBalance ? wanted : 0;
    }

    /** Mitad baja de {@code pesos}, para sincronizar con {@link #join}. */
    public static int low(int pesos) {
        return pesos & HALF_MASK;
    }

    /** Mitad alta de {@code pesos}. */
    public static int high(int pesos) {
        return pesos >> HALF_BITS;
    }

    public static int join(int low, int high) {
        return high << HALF_BITS | low;
    }

    private static int atLeastZero(int pesos) {
        return Math.max(0, pesos);
    }
}
