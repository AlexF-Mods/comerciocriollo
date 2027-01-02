package io.github.alexf6.comerciocriollo.job;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * Mapas de los pueblos que sugieren los encargos. Hay uno por pueblo, compartido como las copias de un mapa: así no se
 * crea un archivo nuevo en el mundo cada vez que alguien mira la tienda.
 */
public final class TownMaps extends SavedData {

    private record Entry(BlockPos town, MapId map) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("town").forGetter(Entry::town),
                MapId.CODEC.fieldOf("map").forGetter(Entry::map)).apply(instance, Entry::new));
    }

    private static final Codec<TownMaps> CODEC = Entry.CODEC.listOf().fieldOf("maps").codec()
            .xmap(TownMaps::new, maps -> maps.byTown.entrySet().stream()
                    .map(entry -> new Entry(entry.getKey(), entry.getValue())).toList());

    private static final SavedDataType<TownMaps> TYPE =
            new SavedDataType<>(ComercioCriolloMod.id("town_maps"), TownMaps::new, CODEC, null);

    /** Cada píxel son cuatro bloques, como en los mapas de explorador. */
    private static final byte ZOOM = 2;

    private final Map<BlockPos, MapId> byTown = new HashMap<>();

    private TownMaps() {
    }

    private TownMaps(List<Entry> saved) {
        saved.forEach(entry -> byTown.put(entry.town(), entry.map()));
    }

    /**
     * Mapa del pueblo que hoy sugieren los tableros cerca de {@code pos}, o {@code ItemStack.EMPTY} si no hay ninguno.
     * Buscarlo es cosa de {@link JobAreas}, una vez al día por zona; dibujarlo, una vez por pueblo.
     */
    public static ItemStack mapFrom(ServerLevel level, BlockPos pos) {
        return JobAreas.of(level).today(level, pos).destination()
                .map(town -> level.getDataStorage().computeIfAbsent(TYPE).mapOf(level, town))
                .orElse(ItemStack.EMPTY);
    }

    private ItemStack mapOf(ServerLevel level, BlockPos town) {
        ItemStack stack = new ItemStack(Items.FILLED_MAP);
        MapId known = byTown.get(town);
        if (known != null && MapItem.getSavedData(known, level) != null) {
            stack.set(DataComponents.MAP_ID, known);
        } else {
            MapItem.applyNewSavedData(level, stack, town.getX(), town.getZ(), ZOOM, true, true);
            MapItem.renderBiomePreviewMap(level, stack);
            byTown.put(town, stack.get(DataComponents.MAP_ID));
            setDirty();
        }
        MapItemSavedData.addTargetDecoration(stack, town, "+", MapDecorationTypes.PLAINS_VILLAGE);
        stack.set(DataComponents.ITEM_NAME, Component.translatable("item.comerciocriollo.mapa_pueblo"));
        return stack;
    }
}
