package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.comerciocriollo.logic.VehiclePrices;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class VehiclePricesTest {

    @Test
    void everyPriceFitsInOneStack() {
        for (VehiclePrices.Price price : VehiclePrices.ALL) {
            assertTrue(price.pesos() > 0 && price.pesos() <= VehiclePrices.MAX_PRICE, price.toString());
        }
    }

    @Test
    void everyUpgradeFitsInTwoStacks() {
        for (VehiclePrices.Price price : VehiclePrices.UPGRADES) {
            assertTrue(price.pesos() > 0 && price.pesos() <= VehiclePrices.MAX_UPGRADE_PRICE, price.toString());
        }
    }

    @Test
    void nothingIsListedTwice() {
        long distinct = Stream.concat(VehiclePrices.ALL.stream(), VehiclePrices.UPGRADES.stream())
                .map(VehiclePrices.Price::item).distinct().count();
        assertEquals(VehiclePrices.ALL.size() + VehiclePrices.UPGRADES.size(), distinct);
    }
}
