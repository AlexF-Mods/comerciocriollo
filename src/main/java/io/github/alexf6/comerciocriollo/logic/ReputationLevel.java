package io.github.alexf6.comerciocriollo.logic;

import java.util.Locale;
import java.util.Optional;

/** Niveles de confianza de un pueblo con un jugador, de menor a mayor. Añadir uno es añadir una entrada. */
public enum ReputationLevel {
    FORASTERO(0, 0),
    CONOCIDO(6, 5),
    VECINO(20, 10),
    COMPADRE(50, 15);

    /** Puntos por completar un pedido en el tablero del pueblo. */
    public static final int SUPPLY_POINTS = 1;
    /** Puntos por entregar un paquete, tanto en el pueblo que lo envía como en el que lo recibe. */
    public static final int DELIVERY_POINTS = 2;
    /** Puntos por llevar a un viajero, en los dos pueblos. */
    public static final int PASSENGER_POINTS = 3;
    private static final int CRATES_PER_POINT = 6;
    /** Tope de puntos guardados: muy por encima del último nivel y lejos de desbordar un {@code int}. */
    public static final int MAX_POINTS = 1_000_000;
    /**
     * Distancia horizontal máxima, en bloques, entre el centro de un pueblo y lo que pertenece a él. El doble es menor
     * que {@link JobLogic#MIN_DELIVERY_DISTANCE}: una entrega siempre une dos pueblos distintos.
     */
    public static final int TOWN_RADIUS = 128;

    private final int minPoints;
    private final int discountPercent;

    ReputationLevel(int minPoints, int discountPercent) {
        this.minPoints = minPoints;
        this.discountPercent = discountPercent;
    }

    public int minPoints() {
        return minPoints;
    }

    /** Descuento con los comerciantes del pueblo, en porcentaje. */
    public int discountPercent() {
        return discountPercent;
    }

    public Optional<ReputationLevel> next() {
        return ordinal() + 1 < values().length ? Optional.of(values()[ordinal() + 1]) : Optional.empty();
    }

    /** Parte final de sus claves de traducción. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Nivel que corresponde a {@code points}; los negativos cuentan como cero. O(niveles). */
    public static ReputationLevel of(int points) {
        ReputationLevel reached = FORASTERO;
        for (ReputationLevel level : values()) {
            if (points >= level.minPoints) {
                reached = level;
            }
        }
        return reached;
    }

    /** Puntos por entregar {@code crates} guacales juntos, en los dos pueblos: uno por cada seis. */
    public static int cargoPoints(int crates) {
        return Math.max(0, crates) / CRATES_PER_POINT;
    }

    /** Suma sin pasar de {@link #MAX_POINTS} ni bajar de cero. */
    public static int addPoints(int current, int earned) {
        return (int) Math.clamp((long) current + earned, 0, MAX_POINTS);
    }
}
