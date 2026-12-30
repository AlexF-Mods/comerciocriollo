package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.comerciocriollo.logic.VehiclePrices;
import org.junit.jupiter.api.Test;

class VehiclePricesTest {

    @Test
    void everyPriceFitsInOneStack() {
        for (VehiclePrices.Price price : VehiclePrices.ALL) {
            assertTrue(price.pesos() > 0 && price.pesos() <= VehiclePrices.MAX_PRICE, price.toString());
        }
    }

    @Test
    void noVehicleIsListedTwice() {
        assertEquals(VehiclePrices.ALL.size(), VehiclePrices.ALL.stream().map(VehiclePrices.Price::vehicle).distinct().count());
    }
}
