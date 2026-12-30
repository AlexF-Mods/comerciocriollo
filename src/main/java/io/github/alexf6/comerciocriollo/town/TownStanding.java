package io.github.alexf6.comerciocriollo.town;

import io.github.alexf6.comerciocriollo.ModAchievements;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/** Lo que un jugador ve y gana con su confianza en un pueblo. Solo en el servidor. */
public final class TownStanding {

    private TownStanding() {
    }

    public static ReputationLevel levelAt(ServerLevel level, BlockPos pos, Player player) {
        return ReputationLevel.of(TownReputation.of(level).points(pos, player.getUUID()));
    }

    /** Suma puntos en el pueblo de {@code board} y avisa si sube de nivel. */
    public static void earn(ServerLevel level, BlockPos board, Player player, int points) {
        if (points <= 0) {
            return;
        }
        ReputationLevel before = levelAt(level, board, player);
        TownReputation.of(level).earn(board, player.getUUID(), points);
        ReputationLevel after = levelAt(level, board, player);
        if (after == before) {
            return;
        }
        player.sendSystemMessage(Component.translatable("message.comerciocriollo.reputation.level_up",
                name(after), board.getX(), board.getZ(), after.discountPercent()).withStyle(ChatFormatting.GOLD));
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
        ModAchievements.award(player, "town_" + after.key());
    }

    /** Nivel y puntos que faltan, para el título del tablero: «Vecino 23/50». */
    public static Component progress(ServerLevel level, BlockPos board, Player player) {
        int points = TownReputation.of(level).points(board, player.getUUID());
        ReputationLevel current = ReputationLevel.of(points);
        return current.next()
                .map(next -> Component.translatable("reputation.comerciocriollo.progress",
                        name(current), points, next.minPoints()))
                .orElseGet(() -> name(current));
    }

    private static MutableComponent name(ReputationLevel level) {
        return Component.translatable("reputation.comerciocriollo." + level.key());
    }
}
