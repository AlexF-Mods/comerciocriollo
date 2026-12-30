package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import io.github.alexf6.comerciocriollo.logic.SupplyJobs;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Encargos del día de un tablero. No trabaja por tick: se renueva cuando alguien lo abre en un día nuevo. */
public class JobBoardBlockEntity extends BlockEntity {

    /** Pueblos a los que se puede sugerir llevar un paquete. */
    private static final TagKey<Structure> DESTINATIONS =
            TagKey.create(Registries.STRUCTURE, ComercioCriolloMod.id("job_destinations"));

    private static final int SUPPLY_JOBS = 4;
    private static final int SUPPLY_USES = 2;
    private static final int PACKAGES = 4;
    /** Se busca alrededor de un punto alejado, para no encontrar el pueblo de este mismo tablero. */
    private static final int SEARCH_OFFSET = 1_000;
    private static final int SEARCH_DIRECTIONS = 4;
    /** En celdas de la cuadrícula de pueblos (32 chunks cada una). */
    private static final int SEARCH_RADIUS = 4;
    private static final double REACH = 8.0;

    private long day = -1;
    private int[] uses = new int[0];
    private Optional<BlockPos> destination = Optional.empty();
    /** {@code null} hasta que alguien abre el tablero. */
    private MerchantOffers offers;

    public JobBoardBlockEntity(BlockPos pos, BlockState state) {
        super(JobBlocks.BOARD_ENTITY, pos, state);
    }

    void openFor(ServerLevel level, Player player) {
        long today = JobLogic.dayOf(level.getGameTime());
        if (today != day) {
            day = today;
            uses = new int[0];
            destination = findTown(level);
            offers = null;
            setChanged();
        }
        if (offers == null) {
            offers = buildOffers(level);
        }
        new JobBoardMerchant(this, offers).open(player, getBlockState().getBlock().getName());
    }

    boolean isCurrent(MerchantOffers shown) {
        return shown == offers && level != null && JobLogic.dayOf(level.getGameTime()) == day;
    }

    boolean isReachableBy(Player player) {
        return !isRemoved() && player.level() == level
                && player.distanceToSqr(Vec3.atCenterOf(worldPosition)) <= REACH * REACH;
    }

    private MerchantOffers buildOffers(ServerLevel level) {
        MerchantOffers list = new MerchantOffers();
        ItemStack parcel = new ItemStack(ModItems.PAQUETE);
        parcel.set(Delivery.COMPONENT, new Delivery(GlobalPos.of(level.dimension(), worldPosition), destination));
        list.add(new MerchantOffer(new ItemCost(ModItems.PESO_COLOMBIANO, JobLogic.DEPOSIT), parcel, PACKAGES, 0, 0.0F));

        List<MerchantOffer> supplies = availableSupplies();
        for (int index : JobLogic.pick(JobLogic.seed(day, worldPosition.asLong()), supplies.size(), SUPPLY_JOBS)) {
            list.add(supplies.get(index));
        }
        for (int i = 0; i < Math.min(uses.length, list.size()); i++) {
            MerchantOffer offer = list.get(i);
            for (int used = 0; used < Math.min(uses[i], offer.getMaxUses()); used++) {
                offer.increaseUses();
            }
        }
        return list;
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

    /** Prueba cuatro direcciones, cada vez más lejos, y se queda con el primer pueblo que sirva. Una vez al día. */
    private Optional<BlockPos> findTown(ServerLevel level) {
        double start = new SplittableRandom(JobLogic.seed(day, worldPosition.asLong())).nextDouble(Math.TAU);
        for (int i = 0; i < SEARCH_DIRECTIONS; i++) {
            double angle = start + i * Math.TAU / SEARCH_DIRECTIONS;
            int offset = SEARCH_OFFSET * (i + 1);
            BlockPos from = worldPosition.offset((int) (Math.cos(angle) * offset), 0, (int) (Math.sin(angle) * offset));
            BlockPos town = level.findNearestMapStructure(DESTINATIONS, from, SEARCH_RADIUS, false);
            if (town != null && JobLogic.deliveryPay(horizontalDistance(worldPosition, town)) > 0) {
                return Optional.of(town);
            }
        }
        return Optional.empty();
    }

    static double horizontalDistance(BlockPos a, BlockPos b) {
        return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("Day", day);
        output.putIntArray("Uses", offers == null ? uses : offers.stream().mapToInt(MerchantOffer::getUses).toArray());
        output.storeNullable("Destination", BlockPos.CODEC, destination.orElse(null));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        day = input.getLongOr("Day", -1L);
        uses = input.getIntArray("Uses").orElseGet(() -> new int[0]);
        destination = input.read("Destination", BlockPos.CODEC);
        offers = null;
    }
}
