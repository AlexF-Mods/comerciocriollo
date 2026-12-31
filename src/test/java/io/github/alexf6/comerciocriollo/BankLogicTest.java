package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.comerciocriollo.logic.BankLogic;
import org.junit.jupiter.api.Test;

class BankLogicTest {

    private static final int MAX = BankLogic.MAX_BALANCE;

    @Test
    void depositsAreLimitedByWhatIsCarriedAndByTheAccount() {
        assertEquals(16, BankLogic.deposit(0, 100, 16));
        assertEquals(5, BankLogic.deposit(0, 5, 64));
        assertEquals(100, BankLogic.deposit(0, 100, Integer.MAX_VALUE));
        assertEquals(3, BankLogic.deposit(MAX - 3, 100, 64));
        assertEquals(0, BankLogic.deposit(MAX, 100, 64));
    }

    @Test
    void withdrawalsAreLimitedByTheBalanceAndByTheRoom() {
        assertEquals(64, BankLogic.withdraw(500, 1000, 64));
        assertEquals(10, BankLogic.withdraw(10, 1000, 64));
        assertEquals(7, BankLogic.withdraw(500, 7, 64));
        assertEquals(0, BankLogic.withdraw(500, 0, 64));
    }

    @Test
    void negativeRequestsMoveNothing() {
        assertEquals(0, BankLogic.deposit(10, 10, -5));
        assertEquals(0, BankLogic.withdraw(10, 10, -5));
        assertEquals(0, BankLogic.transfer(10, 0, -5));
        assertEquals(0, BankLogic.transfer(10, 0, Integer.MIN_VALUE));
    }

    @Test
    void transfersAreAllOrNothing() {
        assertEquals(64, BankLogic.transfer(64, 0, 64));
        assertEquals(0, BankLogic.transfer(63, 0, 64));
        assertEquals(0, BankLogic.transfer(100, MAX - 10, 64));
        assertEquals(0, BankLogic.transfer(100, 0, 0));
        assertEquals(0, BankLogic.transfer(100, 0, Integer.MAX_VALUE));
    }

    @Test
    void theBalanceSurvivesTheSixteenBitTrip() {
        for (int pesos : new int[]{0, 1, 32_767, 32_768, 65_535, 65_536, 999_999, MAX}) {
            assertTrue(BankLogic.low(pesos) <= Short.MAX_VALUE && BankLogic.high(pesos) <= Short.MAX_VALUE);
            assertEquals(pesos, BankLogic.join((short) BankLogic.low(pesos), (short) BankLogic.high(pesos)));
        }
    }
}
