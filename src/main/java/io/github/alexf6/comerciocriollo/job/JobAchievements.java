package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Logros del tablero, que el juego no detecta solo. Los demás son datos: {@code data/comerciocriollo/advancement}. */
final class JobAchievements {

    private static final String CRITERION = "done";

    private JobAchievements() {
    }

    static void completedJob(Player player) {
        award(player, "first_job");
    }

    /** @param pay pesos que se pagaron por la entrega */
    static void delivered(Player player, int pay) {
        award(player, "first_delivery");
        if (pay >= JobLogic.MAX_DELIVERY_PAY) {
            award(player, "long_delivery");
        }
    }

    /** Un datapack puede quitar el logro: entonces no pasa nada. */
    private static void award(Player player, String name) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        AdvancementHolder advancement = serverPlayer.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(ComercioCriolloMod.MOD_ID, name));
        if (advancement != null) {
            serverPlayer.getAdvancements().award(advancement, CRITERION);
        }
    }
}
