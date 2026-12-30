package io.github.alexf6.comerciocriollo;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Entrega los logros que el juego no detecta solo. Los demás son datos: {@code data/comerciocriollo/advancement}. */
public final class ModAchievements {

    private static final String CRITERION = "done";

    private ModAchievements() {
    }

    /** Si el logro no existe (un datapack puede quitarlo, o ese paso no tiene) no pasa nada. */
    public static void award(Player player, String name) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        AdvancementHolder advancement = serverPlayer.level().getServer().getAdvancements()
                .get(ComercioCriolloMod.id(name));
        if (advancement != null) {
            serverPlayer.getAdvancements().award(advancement, CRITERION);
        }
    }
}
