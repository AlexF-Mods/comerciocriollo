package io.github.alexf6.comerciocriollo.town;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.logic.ReputationLevel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Puntos de cada jugador en cada pueblo de una dimensión. Un pueblo es la zona alrededor del primer tablero donde
 * alguien cumplió un encargo; se guarda en el mundo y no en el bloque, así mover el tablero no borra la confianza.
 */
public final class TownReputation extends SavedData {

    private static final Codec<TownReputation> CODEC =
            Town.CODEC.listOf().fieldOf("towns").codec().xmap(TownReputation::new, saved -> List.copyOf(saved.towns));

    private static final SavedDataType<TownReputation> TYPE =
            new SavedDataType<>(ComercioCriolloMod.id("town_reputation"), TownReputation::new, CODEC, null);

    private final List<Town> towns = new ArrayList<>();

    private TownReputation() {
    }

    private TownReputation(List<Town> saved) {
        towns.addAll(saved);
    }

    public static TownReputation of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Puntos de {@code player} en el pueblo de {@code pos}; 0 si ahí no hay ninguno. O(pueblos). */
    public int points(BlockPos pos, UUID player) {
        Town town = townAt(pos);
        return town == null ? 0 : town.points.getOrDefault(player, 0);
    }

    /** Suma puntos en el pueblo de {@code board}, que se crea si es su primer encargo. O(pueblos). */
    void earn(BlockPos board, UUID player, int earned) {
        Town town = townAt(board);
        if (town == null) {
            town = new Town(board.immutable(), Map.of());
            towns.add(town);
        }
        town.points.merge(player, earned, ReputationLevel::addPoints);
        setDirty();
    }

    /** El pueblo más cercano que alcanza {@code pos}, o {@code null}. */
    private Town townAt(BlockPos pos) {
        Town nearest = null;
        double best = (double) ReputationLevel.TOWN_RADIUS * ReputationLevel.TOWN_RADIUS;
        for (Town town : towns) {
            double dx = town.center.getX() - pos.getX();
            double dz = town.center.getZ() - pos.getZ();
            double distance = dx * dx + dz * dz;
            if (distance <= best) {
                best = distance;
                nearest = town;
            }
        }
        return nearest;
    }

    private record Town(BlockPos center, Map<UUID, Integer> points) {

        private static final Codec<Town> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("center").forGetter(Town::center),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.intRange(0, ReputationLevel.MAX_POINTS))
                        .fieldOf("points").forGetter(Town::points)
        ).apply(instance, Town::new));

        private Town {
            points = new HashMap<>(points);  // El códec entrega mapas inmutables
        }
    }
}
