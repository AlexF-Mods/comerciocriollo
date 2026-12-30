package io.github.alexf6.comerciocriollo;

import io.github.alexf6.comerciocriollo.logic.EconomyLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EconomyLogicTest {

    @Test
    void sombreroVueltiaoAppliesDiscountWithMinimumPriceFloor() {
        assertEquals(28, EconomyLogic.computeDiscountedTradeCost(28, false));
        assertEquals(21, EconomyLogic.computeDiscountedTradeCost(28, true));
        assertEquals(3, EconomyLogic.computeDiscountedTradeCost(4, true));
        assertEquals(1, EconomyLogic.computeDiscountedTradeCost(1, true));
        assertEquals(1, EconomyLogic.computeDiscountedTradeCost(0, true));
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
