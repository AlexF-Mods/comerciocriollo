package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.ModAchievements;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import net.minecraft.world.entity.player.Player;

/** Logros del tablero de encargos. */
final class JobAchievements {

    private JobAchievements() {
    }

    static void droveTraveler(Player player) {
        ModAchievements.award(player, "first_passenger");
    }

    static void completedJob(Player player) {
        ModAchievements.award(player, "first_job");
    }

    /** @param pay pesos que se pagaron por la entrega */
    static void delivered(Player player, int pay) {
        ModAchievements.award(player, "first_delivery");
        if (pay >= JobLogic.MAX_DELIVERY_PAY) {
            ModAchievements.award(player, "long_delivery");
        }
    }
}
