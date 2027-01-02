package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.logic.EconomyLogic;
import io.github.alexf6.comerciocriollo.town.TownStanding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;
import java.util.Optional;

/**
 * Clase base compartida para los comerciantes locales del mod. Maneja la interfaz vanilla de comercio, la recompensa de XP
 * y el descuento de cada cliente (Sombrero Vueltiao y confianza del pueblo) preservando los usos previos.
 */
public abstract class FolkMerchantEntity extends AbstractVillager {

    /**
     * Definición base de una oferta comercial para recalcular descuentos por cliente sin perder usos.
     */
    public record OfferSpec(
            Item currency,
            int baseCost,
            boolean applyDiscount,
            ItemStack result,
            int maxUses,
            int xp
    ) {
        public OfferSpec(Item currency, int baseCost, boolean applyDiscount, Item result, int count, int maxUses,
                         int xp) {
            this(currency, baseCost, applyDiscount, new ItemStack(result, count), maxUses, xp);
        }

        /**
         * Una casilla solo admite una pila: lo que pase de ahí se paga en la segunda, hasta dos pilas. El descuento sale
         * de la primera y va aparte del precio base, así la pantalla muestra el precio normal tachado.
         */
        public MerchantOffer toOffer(int discountPercent, int preservedUses) {
            int firstCost = Math.min(baseCost, currency.getDefaultMaxStackSize());
            int secondCost = baseCost - firstCost;
            MerchantOffer offer = new MerchantOffer(
                    new ItemCost(currency, firstCost),
                    secondCost > 0 ? Optional.of(new ItemCost(currency, secondCost)) : Optional.empty(),
                    result.copy(),
                    maxUses,
                    xp,
                    0.05F
            );
            if (applyDiscount) {
                offer.setSpecialPriceDiff(EconomyLogic.discountedCost(baseCost, discountPercent) - baseCost);
            }
            int cappedUses = Math.min(preservedUses, maxUses);
            for (int i = 0; i < cappedUses; i++) {
                offer.increaseUses();
            }
            return offer;
        }
    }

    /** Radio, en bloques, del que no se aleja un comerciante que nace en una estructura. */
    private static final int STRUCTURE_HOME_RADIUS = 10;
    /** Lo mismo para quien atiende un puesto de mercado: siempre a la vista de su mostrador. */
    protected static final int STALL_HOME_RADIUS = 3;

    /** Descuento con el que están calculadas las ofertas; -1 si hay que calcularlas. */
    private int offersDiscount = -1;
    private long lastRestockTick;

    protected FolkMerchantEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.45);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 0.75));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.5));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    protected abstract List<OfferSpec> buildOfferSpecs();

    /**
     * Pone al día lo que cambia entre visitas, al abrir la tienda.
     *
     * @return si hay que rehacer las ofertas
     */
    protected boolean updateStock(ServerLevel level) {
        return false;
    }

    /** Cuánto se aleja, en bloques, del sitio donde lo puso una estructura. */
    protected int homeRadius() {
        return STRUCTURE_HOME_RADIUS;
    }

    /** Los que vienen con un pueblo se quedan cerca de su puesto. */
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            SpawnGroupData spawnData
    ) {
        if (spawnReason == EntitySpawnReason.STRUCTURE) {
            this.setHomeTo(this.blockPosition(), homeRadius());
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnData);
    }

    /** Como los aldeanos, no desaparecen al alejarse el jugador. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    /** Se comprueba al abrir la tienda, no en cada tick. */
    private void restockIfDue() {
        long now = this.level().getGameTime();
        if (EconomyLogic.isRestockDue(lastRestockTick, now)) {
            this.getOffers().forEach(MerchantOffer::resetUses);
            lastRestockTick = now;
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("LastRestock", lastRestockTick);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        lastRestockTick = input.getLongOr("LastRestock", 0L);
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        rebuildOffers(0);
    }

    private void rebuildOffers(int discountPercent) {
        List<OfferSpec> specs = buildOfferSpecs();
        MerchantOffers offers = this.getOffers();
        int[] previousUses = new int[specs.size()];
        for (int i = 0; i < Math.min(offers.size(), specs.size()); i++) {
            previousUses[i] = offers.get(i).getUses();
        }
        offers.clear();
        for (int i = 0; i < specs.size(); i++) {
            offers.add(specs.get(i).toOffer(discountPercent, previousUses[i]));
        }
        offersDiscount = discountPercent;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isAlive() || this.isTrading() || this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.CONSUME;
        }

        boolean wearingVueltiao = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SOMBRERO_VUELTIAO);
        int discount = EconomyLogic.discountPercent(
                wearingVueltiao, TownStanding.levelAt(serverLevel, this.blockPosition(), player));
        if (updateStock(serverLevel) || this.getOffers().isEmpty() || offersDiscount != discount) {
            rebuildOffers(discount);
        }
        restockIfDue();

        this.setTradingPlayer(player);
        this.openTradingScreen(player, this.getDisplayName(), 1);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            int xp = 3 + this.random.nextInt(4);
            this.level().addFreshEntity(new ExperienceOrb(this.level(), getX(), getY() + 0.5, getZ(), xp));
        }
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean isYesSound) {
        return isYesSound ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }
}
