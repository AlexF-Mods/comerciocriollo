package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ReputationLevelTest {

    @Test
    void levelsStartExactlyAtTheirPoints() {
        assertEquals(ReputationLevel.FORASTERO, ReputationLevel.of(-5));
        assertEquals(ReputationLevel.FORASTERO, ReputationLevel.of(0));
        for (ReputationLevel level : ReputationLevel.values()) {
            assertEquals(level, ReputationLevel.of(level.minPoints()));
            level.next().ifPresent(next -> {
                assertEquals(level, ReputationLevel.of(next.minPoints() - 1));
                assertTrue(next.minPoints() > level.minPoints() && next.discountPercent() > level.discountPercent());
            });
        }
        assertEquals(ReputationLevel.COMPADRE, ReputationLevel.of(Integer.MAX_VALUE));
        assertEquals(Optional.empty(), ReputationLevel.COMPADRE.next());
    }

    @Test
    void pointsNeverOverflowNorGoBelowZero() {
        assertEquals(3, ReputationLevel.addPoints(1, 2));
        assertEquals(ReputationLevel.MAX_POINTS, ReputationLevel.addPoints(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertEquals(0, ReputationLevel.addPoints(1, -5));
    }

    @Test
    void cargoGivesAPointForEverySixCrates() {
        assertEquals(0, ReputationLevel.cargoPoints(-6));
        assertEquals(0, ReputationLevel.cargoPoints(5));
        assertEquals(6, ReputationLevel.cargoPoints(36));
    }

    @Test
    void aDeliveryAlwaysJoinsTwoDifferentTowns() {
        assertTrue(2 * ReputationLevel.TOWN_RADIUS < JobLogic.MIN_DELIVERY_DISTANCE);
    }
}
