package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.compat.GarageVehicles;
import io.github.alexf6.comerciocriollo.logic.JobLogic;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Viajero de un encargo: espera cerca del tablero a quien tomó su tiquete, se sube a su vehículo de {@code garage} y
 * se baja cuando esa persona se baja. No camina hasta el destino. Es invulnerable, para que un atropello o un zombi no
 * arruinen el encargo, y se va solo si nadie lo lleva.
 */
public class ViajeroEntity extends PathfinderMob {

    /** Aspectos: estudiante, campesina y abuelo. */
    public static final int VARIANTS = 3;

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(ViajeroEntity.class, EntityDataSerializers.INT);

    /** Radio, en bloques, que se aleja de donde espera. */
    private static final int WAIT_RADIUS = 5;
    private static final int CHECK_INTERVAL_TICKS = 10;
    /** Lo que se queda en el pueblo después de llegar: medio minuto. */
    private static final int GOODBYE_TICKS = 600;

    /** {@code null} si ya llegó. */
    private UUID driver;
    /** Tablero donde lo recogieron: con su tiquete se cobra, y no con el de otro pueblo. */
    private GlobalPos origin;
    /** Tick de juego en el que se va. */
    private long leavesAt = Long.MAX_VALUE;
    /** Si el último vehículo en el que subió es un taxi: paga mejor. */
    private boolean byTaxi;

    public ViajeroEntity(EntityType<? extends ViajeroEntity> type, Level level) {
        super(type, level);
    }

    /** Pone a un viajero al lado de {@code driver}, esperando a que lo lleve. */
    public static void waitFor(ServerLevel level, BlockPos board, Player driver) {
        ViajeroEntity traveler = ModEntities.VIAJERO.create(level, EntitySpawnReason.EVENT);
        if (traveler == null) {
            return;
        }
        traveler.driver = driver.getUUID();
        traveler.origin = GlobalPos.of(level.dimension(), board.immutable());
        traveler.leavesAt = level.getGameTime() + JobLogic.TRAVELER_PATIENCE_TICKS;
        traveler.entityData.set(DATA_VARIANT, level.getRandom().nextInt(VARIANTS));
        traveler.setPermanentlyInvulnerable(true);
        traveler.snapTo(driver.getX(), driver.getY(), driver.getZ(), driver.getYRot() + 180.0F, 0.0F);
        traveler.settle();
        level.addFreshEntity(traveler);
    }

    /** El viajero de {@code driver} más cercano a {@code board} que salió de {@code origin}. */
    public static Optional<ViajeroEntity> arrivingAt(ServerLevel level, BlockPos board, Player driver, GlobalPos origin) {
        AABB around = new AABB(board).inflate(JobLogic.TRAVELER_ARRIVAL_RADIUS);
        return level.getEntitiesOfClass(ViajeroEntity.class, around,
                        traveler -> traveler.isWaitingFor(driver) && origin.equals(traveler.origin)).stream()
                .min(Comparator.comparingDouble(traveler -> traveler.distanceToSqr(Vec3.atCenterOf(board))));
    }

    /** Se baja, se despide y al rato se va. */
    public void arrive() {
        driver = null;
        leavesAt = level().getGameTime() + GOODBYE_TICKS;
        getOff();
        playSound(SoundEvents.VILLAGER_YES, 1.0F, getVoicePitch());
    }

    public boolean cameByTaxi() {
        return byTaxi;
    }

    boolean isWaitingFor(Player player) {
        return player.getUUID().equals(driver);
    }

    /** Vehículo en el que va quien lo lleva, o {@code null}. */
    Entity driverVehicle() {
        Player player = driver == null ? null : level().getPlayerByUUID(driver);
        Entity vehicle = player == null ? null : player.getVehicle();
        return GarageVehicles.isVehicle(vehicle) ? vehicle : null;
    }

    /** Recién bajado hay que esperar un momento para volver a subirse. */
    boolean canBoardYet() {
        return boardingCooldown <= 0;
    }

    void complainAboutSeats() {
        if (level().getPlayerByUUID(driver) instanceof Player player) {
            player.sendOverlayMessage(Component.translatable("message.comerciocriollo.traveler.no_seat"));
        }
    }

    /** Solo viaja con quien tomó el tiquete: así ningún otro vehículo se lo lleva al rozarlo. */
    @Override
    protected boolean canRide(Entity vehicle) {
        return super.canRide(vehicle) && vehicle == driverVehicle();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || tickCount % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        // Sin esto quedaría solo en el vehículo, en el puesto del conductor
        if (isPassenger() && getVehicle() != driverVehicle()) {
            getOff();
        }
        if (isPassenger()) {
            byTaxi = GarageVehicles.isTaxi(getVehicle());
        } else if (level.getGameTime() >= leavesAt) {
            spawnAnim();
            discard();
        }
    }

    private void getOff() {
        stopRiding();
        settle();
    }

    private void settle() {
        setHomeTo(blockPosition(), WAIT_RADIUS);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BoardVehicleGoal(this));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.5));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.4));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide()) {
            String line = driver == null ? "thanks" : isWaitingFor(player) ? "waiting" : "someone_else";
            player.sendOverlayMessage(Component.translatable("message.comerciocriollo.traveler." + line));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public int getVariant() {
        return Math.floorMod(entityData.get(DATA_VARIANT), VARIANTS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", getVariant());
        output.putLong("LeavesAt", leavesAt);
        output.putBoolean("ByTaxi", byTaxi);
        output.storeNullable("Driver", UUIDUtil.CODEC, driver);
        output.storeNullable("Origin", GlobalPos.CODEC, origin);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(DATA_VARIANT, input.getIntOr("Variant", 0));
        leavesAt = input.getLongOr("LeavesAt", Long.MAX_VALUE);
        byTaxi = input.getBooleanOr("ByTaxi", false);
        driver = input.read("Driver", UUIDUtil.CODEC).orElse(null);
        origin = input.read("Origin", GlobalPos.CODEC).orElse(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }
}
