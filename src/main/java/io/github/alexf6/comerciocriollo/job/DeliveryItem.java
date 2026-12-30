package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.logic.JobLogic;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Paquete o tiquete de un encargo de viaje. Su descripción dice de dónde salió y hacia dónde conviene ir. */
public class DeliveryItem extends Item {

    public DeliveryItem(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> consumer,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, display, consumer, flag);
        consumer.accept(Component.translatable(getDescriptionId() + ".rule", JobLogic.MIN_DELIVERY_DISTANCE)
                .withStyle(ChatFormatting.GRAY));
        Delivery delivery = stack.get(Delivery.COMPONENT);
        if (delivery == null) {
            return;
        }
        BlockPos origin = delivery.origin().pos();
        consumer.accept(Component.translatable("item.comerciocriollo.delivery.origin", origin.getX(), origin.getZ())
                .withStyle(ChatFormatting.DARK_GRAY));
        delivery.destination().ifPresent(town -> consumer.accept(
                Component.translatable("item.comerciocriollo.delivery.destination", town.getX(), town.getZ())
                        .withStyle(ChatFormatting.GOLD)));
    }
}
