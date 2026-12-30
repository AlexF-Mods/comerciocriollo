package io.github.alexf6.comerciocriollo.job;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Guacal de carga. A cuestas pesa mucho: quien lo lleva camina despacio y no puede montar en nada ni planear, así que
 * tiene que viajar en un baúl.
 */
public class CrateItem extends DeliveryItem {

    private static final int CHECK_INTERVAL_TICKS = 10;
    private static final int EFFECT_TICKS = 30;
    /** Lentitud IV: 60 % más lento. */
    private static final int SLOWNESS_AMPLIFIER = 3;

    public CrateItem(Properties properties) {
        super(properties);
    }

    /** Corre por cada guacal; todos coinciden en el mismo tick y el segundo ya encuentra al jugador a pie. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if (owner.tickCount % CHECK_INTERVAL_TICKS != 0 || !(owner instanceof Player player) || player.isSpectator()) {
            return;
        }
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOWNESS, EFFECT_TICKS, SLOWNESS_AMPLIFIER, true, false, true));
        if (player.isPassenger()) {
            player.stopRiding();
            player.sendOverlayMessage(Component.translatable("message.comerciocriollo.cargo.too_heavy"));
        }
        if (player.isFallFlying()) {
            player.stopFallFlying();
        }
    }

    /** Ni cajas de shulker ni sacos: quitarían el peso. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }
}
