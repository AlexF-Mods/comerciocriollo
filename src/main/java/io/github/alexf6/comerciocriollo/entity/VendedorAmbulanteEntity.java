package io.github.alexf6.comerciocriollo.entity;

import io.github.alexf6.comerciocriollo.item.ModItems;
import io.github.alexf6.comerciocriollo.compat.OptionalItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/**
 * Vendedor ambulante con dos variantes: frutas tropicales ({@link #VARIANT_FRUTAS})
 * y café/artesanías ({@link #VARIANT_CAFE}). Acepta tanto pesos colombianos como esmeraldas
 * y sin {@code gastronomia} vende productos vanilla.
 */
public class VendedorAmbulanteEntity extends FolkMerchantEntity {

    public static final int VARIANT_FRUTAS = 0;
    public static final int VARIANT_CAFE = 1;

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(VendedorAmbulanteEntity.class, EntityDataSerializers.INT);

    public VendedorAmbulanteEntity(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    public int getVariant() {
        return Math.floorMod(this.entityData.get(DATA_VARIANT), 2);
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, Math.floorMod(variant, 2));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, VARIANT_FRUTAS);
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            SpawnGroupData spawnData
    ) {
        setVariant(level.getRandom().nextInt(2));
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, spawnData);
        if (level instanceof ServerLevel serverLevel) {
            this.updateTrades(serverLevel);
        }
        return data;
    }

    @Override
    protected List<OfferSpec> buildOfferSpecs() {
        List<OfferSpec> list = new ArrayList<>();

        if (getVariant() == VARIANT_FRUTAS) {
            addFood(list, ModItems.PESO_COLOMBIANO, 5, "mango_biche", 3, 16, 3);
            addFood(list, ModItems.PESO_COLOMBIANO, 6, "lulo", 3, 16, 3);
            addFood(list, ModItems.PESO_COLOMBIANO, 7, "maracuya", 3, 16, 4);
            addFood(list, Items.EMERALD, 1, "mango_biche", 6, 12, 3);
            addFood(list, Items.EMERALD, 2, "maracuya", 8, 12, 4);
            if (list.isEmpty()) {
                // Sin gastronomia vende fruta vanilla, para no quedarse sin surtido
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 5, true, Items.MELON_SLICE, 6, 16, 3));
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.APPLE, 3, 16, 3));
                list.add(new OfferSpec(Items.EMERALD, 1, true, Items.SWEET_BERRIES, 8, 12, 3));
            }
        } else {
            addFood(list, ModItems.PESO_COLOMBIANO, 6, "cafe_campesino", 2, 16, 4);
            addFood(list, Items.EMERALD, 1, "cafe_campesino", 4, 12, 4);
            list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 6, true, Items.COCOA_BEANS, 8, 16, 3));
            list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 8, true, Items.SUGAR, 8, 16, 2));
            addFood(list, ModItems.PESO_COLOMBIANO, 10, "lulo", 4, 12, 3);

            addFood(list, ModItems.PESO_COLOMBIANO, 7, "tinto", 2, 16, 4);
            addFood(list, ModItems.PESO_COLOMBIANO, 12, "empanada_aji", 2, 12, 5);
            addFood(list, Items.EMERALD, 2, "roasted_coffee_beans", 8, 12, 4);
        }

        // Artesanía exclusiva del vendedor ambulante
        list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 24, true, ModItems.SOMBRERO_VUELTIAO, 1, 4, 8));
        list.add(new OfferSpec(Items.EMERALD, 4, true, ModItems.SOMBRERO_VUELTIAO, 1, 4, 8));
        OptionalItems.fauna("condor_feather").ifPresent(feather ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 14, true, feather, 2, 8, 4)));
        // Para jugar en la mesa de rana del parador, donde también atiende
        OptionalItems.game("argolla").ifPresent(ring ->
                list.add(new OfferSpec(ModItems.PESO_COLOMBIANO, 3, true, ring, 1, 8, 1)));

        return list;
    }

    private static void addFood(
            List<OfferSpec> list, Item currency, int cost, String foodId, int count, int maxUses, int xp
    ) {
        OptionalItems.food(foodId).ifPresent(food ->
                list.add(new OfferSpec(currency, cost, true, food, count, maxUses, xp)));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", getVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant(input.getIntOr("Variant", VARIANT_FRUTAS));
    }
}
