package io.github.alexf6.comerciocriollo.client;

import io.github.alexf6.comerciocriollo.bank.AtmMenu;
import io.github.alexf6.comerciocriollo.bank.TransferPayload;
import io.github.alexf6.comerciocriollo.logic.BankLogic;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Pantalla del cajero: saldo, ingresar, retirar y transferir a otro jugador conectado. Sin textura propia. */
public class AtmScreen extends AbstractContainerScreen<AtmMenu> {

    private static final int WIDTH = 214;
    private static final int HEIGHT = 158;
    private static final int MARGIN = 9;
    private static final int LABEL_WIDTH = 60;
    private static final int BUTTON_WIDTH = 32;
    private static final int BUTTON_HEIGHT = 18;
    private static final int GAP = 2;
    private static final int DISPLAY_TOP = 20;
    private static final int DISPLAY_HEIGHT = 34;
    private static final int DEPOSIT_ROW = 60;
    private static final int WITHDRAW_ROW = 82;
    private static final int RECIPIENT_ROW = 110;
    private static final int TRANSFER_ROW = 132;

    private static final int BODY = 0xFF27457C;
    private static final int LIGHT = 0xFF4A6FB3;
    private static final int DARK = 0xFF14264A;
    private static final int STRIPE = 0xFFF5C21B;
    private static final int DISPLAY = 0xFF0D2B22;
    private static final int DISPLAY_TEXT = 0xFF7DF0B0;
    private static final int TEXT = 0xFFFFFFFF;

    private final List<Button> depositButtons = new ArrayList<>();
    private final List<Button> withdrawButtons = new ArrayList<>();
    private final List<Button> transferButtons = new ArrayList<>();
    private Button recipientButton;
    /** Los demás jugadores conectados, por nombre; se refresca una vez por tick. */
    private List<PlayerInfo> others = List.of();
    private PlayerInfo recipient;

    public AtmScreen(AtmMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        depositButtons.clear();
        withdrawButtons.clear();
        transferButtons.clear();
        int amounts = BankLogic.AMOUNTS.length;
        for (int i = 0; i < amounts; i++) {
            int amount = BankLogic.AMOUNTS[i];
            int deposit = i;
            int withdraw = amounts + i;
            Component label = amount == Integer.MAX_VALUE
                    ? Component.translatable("container.comerciocriollo.bank.all") : Component.literal(Integer.toString(amount));
            depositButtons.add(amountButton(i, DEPOSIT_ROW, label, () -> press(deposit)));
            withdrawButtons.add(amountButton(i, WITHDRAW_ROW, label, () -> press(withdraw)));
            if (amount != Integer.MAX_VALUE) {
                transferButtons.add(amountButton(i, TRANSFER_ROW, label, () -> transfer(amount)));
            }
        }
        recipientButton = addRenderableWidget(Button.builder(Component.empty(), button -> nextRecipient())
                .bounds(buttonX(0), topPos + RECIPIENT_ROW, 4 * BUTTON_WIDTH + 3 * GAP, BUTTON_HEIGHT).build());
        refresh();
    }

    private Button amountButton(int column, int row, Component label, Runnable action) {
        return addRenderableWidget(Button.builder(label, button -> action.run())
                .bounds(buttonX(column), topPos + row, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private int buttonX(int column) {
        return leftPos + MARGIN + LABEL_WIDTH + column * (BUTTON_WIDTH + GAP);
    }

    private void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    private void transfer(int pesos) {
        if (recipient != null) {
            ClientPlayNetworking.send(new TransferPayload(recipient.getProfile().id(), pesos));
        }
    }

    private void nextRecipient() {
        if (!others.isEmpty()) {
            recipient = others.get((others.indexOf(recipient) + 1) % others.size());
            refresh();
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        others = minecraft.player.connection.getListedOnlinePlayers().stream()
                .filter(info -> !info.getProfile().id().equals(minecraft.player.getUUID()))
                .sorted(Comparator.comparing(info -> info.getProfile().name(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        if (!others.contains(recipient)) {
            recipient = others.isEmpty() ? null : others.getFirst();
        }
        recipientButton.active = others.size() > 1;
        recipientButton.setMessage(recipient == null
                ? Component.translatable("container.comerciocriollo.bank.nobody")
                : Component.literal(recipient.getProfile().name()));
        depositButtons.forEach(button -> button.active = menu.carried() > 0);
        withdrawButtons.forEach(button -> button.active = menu.balance() > 0);
        for (int i = 0; i < transferButtons.size(); i++) {
            transferButtons.get(i).active = recipient != null && menu.balance() >= BankLogic.AMOUNTS[i];
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, DARK);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, LIGHT);
        graphics.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, BODY);
        graphics.fill(x + MARGIN, y + 16, x + imageWidth - MARGIN, y + 17, STRIPE);
        graphics.fill(x + MARGIN - 1, y + DISPLAY_TOP, x + imageWidth - MARGIN + 1, y + DISPLAY_TOP + DISPLAY_HEIGHT, DARK);
        graphics.fill(x + MARGIN, y + DISPLAY_TOP + 1,
                x + imageWidth - MARGIN, y + DISPLAY_TOP + DISPLAY_HEIGHT - 1, DISPLAY);
        graphics.fill(x + MARGIN, y + 104, x + imageWidth - MARGIN, y + 105, LIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, MARGIN, 6, TEXT, false);
        graphics.text(font, Component.translatable("container.comerciocriollo.bank.balance", menu.balance()),
                MARGIN + 5, DISPLAY_TOP + 7, DISPLAY_TEXT, false);
        graphics.text(font, Component.translatable("container.comerciocriollo.bank.carried", menu.carried()),
                MARGIN + 5, DISPLAY_TOP + 20, DISPLAY_TEXT, false);
        label(graphics, "deposit", DEPOSIT_ROW);
        label(graphics, "withdraw", WITHDRAW_ROW);
        label(graphics, "recipient", RECIPIENT_ROW);
        label(graphics, "transfer", TRANSFER_ROW);
    }

    private void label(GuiGraphicsExtractor graphics, String key, int row) {
        graphics.text(font, Component.translatable("container.comerciocriollo.bank." + key), MARGIN, row + 5, TEXT, false);
    }
}
