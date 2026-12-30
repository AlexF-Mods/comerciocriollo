package io.github.alexf6.comerciocriollo;

import io.github.alexf6.comerciocriollo.logic.EconomyLogic;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EconomyLogicTest {

    @Test
    void discountsRoundInFavourOfTheCustomerWithAMinimumPrice() {
        assertEquals(28, EconomyLogic.discountedCost(28, 0));
        assertEquals(21, EconomyLogic.discountedCost(28, 25));
        assertEquals(3, EconomyLogic.discountedCost(4, 25));
        assertEquals(1, EconomyLogic.discountedCost(1, 25));
        assertEquals(1, EconomyLogic.discountedCost(0, 25));
        assertEquals(1, EconomyLogic.discountedCost(10, 200));
        assertEquals(10, EconomyLogic.discountedCost(10, -50));
    }

    @Test
    void theHatAddsToTheReputationDiscount() {
        assertEquals(0, EconomyLogic.discountPercent(false, ReputationLevel.FORASTERO));
        assertEquals(25, EconomyLogic.discountPercent(true, ReputationLevel.FORASTERO));
        assertEquals(40, EconomyLogic.discountPercent(true, ReputationLevel.COMPADRE));
    }

    /** Un aldeano da 1 esmeralda (16 pesos) por 4 sandías, que son 36 tajadas; el vendedor las vende de a 6 por 5 pesos. */
    @Test
    void theBiggestDiscountDoesNotAllowReselling() {
        int cost = EconomyLogic.discountedCost(5, EconomyLogic.discountPercent(true, ReputationLevel.COMPADRE));
        assertTrue(cost * 6 > 16, "36 tajadas cuestan " + cost * 6);
    }

    @Test
    void pesoExchangeCalculationIsConsistent() {
        assertEquals(16, EconomyLogic.emeraldsToPesos(1, 16));
        assertEquals(48, EconomyLogic.emeraldsToPesos(3, 16));
        assertEquals(1, EconomyLogic.emeraldsToPesos(0, 0));
    }

    @Test
    void restocksAfterHalfADayAndWhenTheClockGoesBack() {
        long interval = EconomyLogic.RESTOCK_INTERVAL_TICKS;
        assertFalse(EconomyLogic.isRestockDue(1_000, 1_000));
        assertFalse(EconomyLogic.isRestockDue(1_000, 1_000 + interval - 1));
        assertTrue(EconomyLogic.isRestockDue(1_000, 1_000 + interval));
        assertTrue(EconomyLogic.isRestockDue(1_000, 999));
    }
}
