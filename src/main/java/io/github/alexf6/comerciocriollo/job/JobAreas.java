package io.github.alexf6.comerciocriollo.job;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.compat.GarageVehicles;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.SupplyJobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Encargos del día de cada zona de una dimensión. Se guardan en el mundo y no en el bloque: así romper, mover o
 * añadir tableros en la misma zona no devuelve los encargos ya hechos.
 */
final class JobAreas extends SavedData {

    /** Pueblos a los que se puede sugerir llevar un paquete. */
    private static final TagKey<Structure> DESTINATIONS =
            TagKey.create(Registries.STRUCTURE, ComercioCriolloMod.id("job_destinations"));

    private static final int SUPPLY_JOBS = 4;
    private static final int SUPPLY_USES = 2;
    private static final int PACKAGES = 4;
    private static final int PASSENGERS = 3;
    /** Llena el baúl del Yipao; en la moto caben 9. */
    private static final int CRATES = 36;
    /** Se busca alrededor de un punto alejado, para no encontrar el pueblo de esta misma zona. */
    private static final int SEARCH_OFFSET = 1_000;
    private static final int SEARCH_DIRECTIONS = 4;
    /** En celdas de la cuadrícula de pueblos (32 chunks cada una). */
    private static final int SEARCH_RADIUS = 4;

    private static final Codec<JobAreas> CODEC =
            Area.CODEC.listOf().fieldOf("areas").codec().xmap(JobAreas::new, areas -> List.copyOf(areas.byKey.values()));

    private static final SavedDataType<JobAreas> TYPE =
            new SavedDataType<>(ComercioCriolloMod.id("job_areas"), JobAreas::new, CODEC, null);

    private final Map<Long, Area> byKey = new HashMap<>();

    private JobAreas() {
    }

    private JobAreas(List<Area> saved) {
        saved.forEach(area -> byKey.put(area.key, area));
    }

    static JobAreas of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Día visible, el del sol: dormir trae encargos nuevos. */
    private static long today(Level level) {
        return JobLogic.dayOf(level.getOverworldClockTime());
    }

    /** Zona de {@code board} con los encargos de hoy. Al crear una se olvidan las de días anteriores. */
    Area today(ServerLevel level, BlockPos board) {
        long day = today(level);
        long key = JobLogic.areaOf(board.getX(), board.getZ());
        Area area = byKey.get(key);
        if (area == null || area.day != day) {
            byKey.values().removeIf(old -> old.day != day);
            area = new Area(key, day, List.of(), findTown(level, board, JobLogic.seed(day, key)));
            byKey.put(key, area);
            setDirty();
        }
        if (area.offers == null) {
            area.offers = buildOffers(level, board, area);
        }
        return area;
    }

    private static MerchantOffers buildOffers(ServerLevel level, BlockPos board, Area area) {
        MerchantOffers list = new MerchantOffers();
        Delivery delivery = new Delivery(GlobalPos.of(level.dimension(), board), area.destination);
        list.add(tripOffer(ModItems.PAQUETE, delivery, JobLogic.DEPOSIT, PACKAGES));

        List<MerchantOffer> supplies = availableSupplies();
        for (int index : JobLogic.pick(JobLogic.seed(area.day, area.key), supplies.size(), SUPPLY_JOBS)) {
            list.add(supplies.get(index));
        }
        // Siempre al final: los usos se guardan por posición y quitar o poner garage no debe mover los demás
        if (GarageVehicles.isInstalled()) {
            list.add(tripOffer(ModItems.TIQUETE, delivery, JobLogic.DEPOSIT, PASSENGERS));
            list.add(tripOffer(ModItems.GUACAL, delivery, JobLogic.CRATE_DEPOSIT, CRATES));
        }
        for (int i = 0; i < Math.min(area.uses.length, list.size()); i++) {
            MerchantOffer offer = list.get(i);
            for (int used = 0; used < Math.min(area.uses[i], offer.getMaxUses()); used++) {
                offer.increaseUses();
            }
        }
        return list;
    }

    private static MerchantOffer tripOffer(Item item, Delivery delivery, int deposit, int uses) {
        ItemStack result = new ItemStack(item);
        result.set(Delivery.COMPONENT, delivery);
        return new MerchantOffer(new ItemCost(ModItems.PESO_COLOMBIANO, deposit), result, uses, 0, 0.0F);
    }

    private static List<MerchantOffer> availableSupplies() {
        List<MerchantOffer> available = new ArrayList<>();
        for (SupplyJobs.Supply job : SupplyJobs.ALL) {
            BuiltInRegistries.ITEM.getOptional(Identifier.parse(job.item())).ifPresent(item ->
                    available.add(supplyOffer(item, job)));
        }
        return available;
    }

    private static MerchantOffer supplyOffer(Item item, SupplyJobs.Supply job) {
        int count = Math.min(job.count(), item.getDefaultMaxStackSize());
        return new MerchantOffer(new ItemCost(item, count),
                new ItemStack(ModItems.PESO_COLOMBIANO, job.pesos()), SUPPLY_USES, 0, 0.0F);
    }

    /** Prueba cuatro direcciones, cada vez más lejos, y se queda con el primer pueblo que sirva. Una vez al día por zona. */
    private static Optional<BlockPos> findTown(ServerLevel level, BlockPos board, long seed) {
        double start = new SplittableRandom(seed).nextDouble(Math.TAU);
        for (int i = 0; i < SEARCH_DIRECTIONS; i++) {
            double angle = start + i * Math.TAU / SEARCH_DIRECTIONS;
            int offset = SEARCH_OFFSET * (i + 1);
            BlockPos from = board.offset((int) (Math.cos(angle) * offset), 0, (int) (Math.sin(angle) * offset));
            BlockPos town = level.findNearestMapStructure(DESTINATIONS, from, SEARCH_RADIUS, false);
            if (town != null && JobLogic.deliveryPay(JobBoardBlockEntity.horizontalDistance(board, town)) > 0) {
                return Optional.of(town);
            }
        }
        return Optional.empty();
    }

    /** Encargos de una zona en un día. */
    static final class Area {

        private static final Codec<Area> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("key").forGetter(area -> area.key),
                Codec.LONG.fieldOf("day").forGetter(area -> area.day),
                Codec.INT.listOf().fieldOf("uses").forGetter(Area::currentUses),
                BlockPos.CODEC.optionalFieldOf("destination").forGetter(area -> area.destination)
        ).apply(instance, Area::new));

        private final long key;
        private final long day;
        /** Usos guardados; una vez construidas las ofertas mandan los de ellas. */
        private final int[] uses;
        private final Optional<BlockPos> destination;
        /** {@code null} hasta que alguien abre un tablero de la zona. */
        private MerchantOffers offers;

        private Area(long key, long day, List<Integer> uses, Optional<BlockPos> destination) {
            this.key = key;
            this.day = day;
            this.uses = uses.stream().mapToInt(Integer::intValue).toArray();
            this.destination = destination;
        }

        Optional<BlockPos> destination() {
            return destination;
        }

        MerchantOffers offers() {
            return offers;
        }

        boolean isCurrent(Level level) {
            return today(level) == day;
        }

        private List<Integer> currentUses() {
            IntStream current = offers == null ? IntStream.of(uses) : offers.stream().mapToInt(MerchantOffer::getUses);
            return current.boxed().toList();
        }
    }
}
