package io.github.alexf6.comerciocriollo.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;

/** El viajero camina hasta el vehículo de quien lo lleva y se sube cuando está casi detenido. */
final class BoardVehicleGoal extends Goal {

    /** Distancias en bloques al borde del vehículo. */
    private static final double NOTICE_DISTANCE = 16.0;
    private static final double BOARD_DISTANCE = 2.5;
    /** Bloques por tick; más rápido, el vehículo está pasando de largo. */
    private static final double MAX_BOARDING_SPEED = 0.15;
    private static final double WALK_SPEED = 0.7;
    private static final int RETRY_TICKS = 10;

    private final ViajeroEntity traveler;
    private Entity vehicle;
    private int cooldown;
    /** Avisa una vez por parada, no en cada intento. */
    private boolean complained;

    BoardVehicleGoal(ViajeroEntity traveler) {
        this.traveler = traveler;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (traveler.isPassenger()) {
            return false;
        }
        vehicle = traveler.driverVehicle();
        return vehicle != null && isWithin(NOTICE_DISTANCE);
    }

    @Override
    public void start() {
        cooldown = 0;
        complained = false;
    }

    @Override
    public void stop() {
        traveler.getNavigation().stop();
        vehicle = null;
    }

    @Override
    public void tick() {
        traveler.getLookControl().setLookAt(vehicle);
        if (--cooldown > 0) {
            return;
        }
        cooldown = adjustedTickDelay(RETRY_TICKS);
        if (!isWithin(BOARD_DISTANCE)) {
            traveler.getNavigation().moveTo(vehicle, WALK_SPEED);
        } else if (Math.hypot(vehicle.getX() - vehicle.xo, vehicle.getZ() - vehicle.zo) <= MAX_BOARDING_SPEED) {
            board();
        }
    }

    private void board() {
        // Al rozarlo, garage ya pudo haberlo subido en este mismo tick
        if (!traveler.isPassenger() && traveler.canBoardYet() && !traveler.startRiding(vehicle) && !complained) {
            traveler.complainAboutSeats();
            complained = true;
        }
    }

    private boolean isWithin(double distance) {
        return vehicle.getBoundingBox().distanceToSqr(traveler.position()) <= distance * distance;
    }
}
