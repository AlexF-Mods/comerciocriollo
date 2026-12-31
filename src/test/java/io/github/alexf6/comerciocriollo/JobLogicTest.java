package io.github.alexf6.comerciocriollo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.SupplyJobs;
import java.util.Arrays;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class JobLogicTest {

    @Test
    void deliveryPaysNothingWhenTooCloseAndGrowsUpToTheCap() {
        assertEquals(0, JobLogic.deliveryPay(-1));
        assertEquals(0, JobLogic.deliveryPay(299.9));
        assertEquals(0, JobLogic.deliveryPay(Double.NaN));
        assertEquals(8, JobLogic.deliveryPay(300));
        assertEquals(22, JobLogic.deliveryPay(1_000));
        assertEquals(JobLogic.MAX_DELIVERY_PAY, JobLogic.deliveryPay(1e9));
        assertEquals(JobLogic.MAX_DELIVERY_PAY, JobLogic.deliveryPay(Double.POSITIVE_INFINITY));
    }

    @Test
    void everyValidDeliveryReturnsMoreThanTheDeposit() {
        assertTrue(JobLogic.deliveryPay(JobLogic.MIN_DELIVERY_DISTANCE) > JobLogic.DEPOSIT);
    }

    @Test
    void passengersPayMoreThanPackagesAndFitInOneStack() {
        assertEquals(0, JobLogic.passengerPay(299.9));
        for (int distance = JobLogic.MIN_DELIVERY_DISTANCE; distance < 5_000; distance += 50) {
            int pay = JobLogic.passengerPay(distance);
            assertTrue(pay > JobLogic.deliveryPay(distance) && pay <= 64, distance + " -> " + pay);
        }
    }

    @Test
    void everyCrateReturnsMoreThanItsDeposit() {
        assertEquals(0, JobLogic.cratePay(299.9));
        assertEquals(0, JobLogic.cratePay(Double.NaN));
        assertEquals(3, JobLogic.cratePay(300));
        assertTrue(JobLogic.cratePay(300) > JobLogic.CRATE_DEPOSIT);
        assertEquals(5, JobLogic.cratePay(1_000));
        assertEquals(JobLogic.MAX_CRATE_PAY, JobLogic.cratePay(Double.POSITIVE_INFINITY));
    }

    @Test
    void aWaitingPassengerIsNeverCloseToABoardThatPays() {
        assertTrue(JobLogic.TRAVELER_ARRIVAL_RADIUS < JobLogic.MIN_DELIVERY_DISTANCE / 2);
    }

    @Test
    void jobsAreDistinctStableAndInRange() {
        for (long seed = 0; seed < 200; seed++) {
            int[] jobs = JobLogic.pick(seed, 18, 4);
            assertArrayEquals(jobs, JobLogic.pick(seed, 18, 4));
            assertEquals(4, Arrays.stream(jobs).distinct().count());
            assertTrue(Arrays.stream(jobs).allMatch(i -> i >= 0 && i < 18));
        }
        assertEquals(2, JobLogic.pick(1, 2, 4).length);
        assertEquals(0, JobLogic.pick(1, 0, 4).length);
        assertEquals(0, JobLogic.pick(1, 5, -1).length);
    }

    @Test
    void jobsChangeWithTheDay() {
        long different = LongStream.range(0, 50)
                .filter(day -> !Arrays.equals(JobLogic.pick(JobLogic.seed(day, 77), 18, 4),
                        JobLogic.pick(JobLogic.seed(day + 1, 77), 18, 4)))
                .count();
        assertTrue(different >= 45, "solo cambian " + different + " de 50 días");
        assertEquals(0, JobLogic.dayOf(23_999));
        assertEquals(1, JobLogic.dayOf(24_000));
    }

    @Test
    void boardsInTheSameAreaShareJobsAndCannotDeliverToEachOther() {
        int last = JobLogic.AREA_SIZE - 1;
        assertEquals(JobLogic.areaOf(0, 0), JobLogic.areaOf(last, last));
        assertEquals(JobLogic.areaOf(-1, -1), JobLogic.areaOf(-JobLogic.AREA_SIZE, -JobLogic.AREA_SIZE));
        assertEquals(0, JobLogic.deliveryPay(Math.hypot(last, last)));

        int[] sides = {-30_000_000, -JobLogic.AREA_SIZE, 0, JobLogic.AREA_SIZE, 29_999_999};
        long distinct = Arrays.stream(sides).boxed()
                .flatMap(x -> Arrays.stream(sides).mapToObj(z -> JobLogic.areaOf(x, z))).distinct().count();
        assertEquals(sides.length * sides.length, distinct);
    }

    @Test
    void supplyJobsFitTheTradeScreen() {
        for (SupplyJobs.Supply job : SupplyJobs.ALL) {
            assertTrue(job.count() >= 1 && job.count() <= 64 && job.pesos() >= 1 && job.pesos() <= 64, job.toString());
        }
        assertEquals(SupplyJobs.ALL.size(), SupplyJobs.ALL.stream().map(SupplyJobs.Supply::item).distinct().count());
    }

    @Test
    void taxisPayAQuarterMore() {
        assertEquals(0, JobLogic.taxiPay(JobLogic.MIN_DELIVERY_DISTANCE - 1));
        assertEquals(15, JobLogic.taxiPay(JobLogic.MIN_DELIVERY_DISTANCE));
        assertEquals(75, JobLogic.taxiPay(1_000_000));
    }
}
