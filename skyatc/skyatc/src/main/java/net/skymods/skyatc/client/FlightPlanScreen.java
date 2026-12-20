package net.skymods.skyatc.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.skymods.skyatc.network.AtcNetwork;
import net.skymods.skyatc.network.FlightPlanPacket;

public class FlightPlanScreen extends Screen {
    private final InteractionHand hand;
    private EditBox dep;
    private EditBox arr;
    private EditBox alt;

    public FlightPlanScreen(InteractionHand hand) {
        super(Component.literal("Plan de vol"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 55;

        dep = new EditBox(font, cx - 100, y, 200, 20, Component.literal("Départ"));
        arr = new EditBox(font, cx - 100, y + 38, 200, 20, Component.literal("Arrivée"));
        alt = new EditBox(font, cx - 100, y + 76, 200, 20, Component.literal("Altitude"));
        dep.setMaxLength(16);
        arr.setMaxLength(16);
        alt.setMaxLength(4);
        alt.setFilter(s -> s.matches("\\d*"));

        ItemStack st = minecraft.player.getItemInHand(hand);
        CompoundTag t = st.getTag();
        if (t != null) {
            dep.setValue(t.getString("dep"));
            arr.setValue(t.getString("arr"));
            alt.setValue(t.contains("alt") ? String.valueOf(t.getInt("alt")) : "");
        }

        addRenderableWidget(dep);
        addRenderableWidget(arr);
        addRenderableWidget(alt);
        addRenderableWidget(Button.builder(Component.literal("Enregistrer"), b -> save())
                .bounds(cx - 100, y + 108, 200, 20).build());
        setInitialFocus(dep);
    }

    private void save() {
        int a = 0;
        try {
            a = Integer.parseInt(alt.getValue().trim());
        } catch (NumberFormatException ignored) {
            // valeur vide ou invalide -> 0
        }
        AtcNetwork.CHANNEL.sendToServer(new FlightPlanPacket(
                hand == InteractionHand.MAIN_HAND, dep.getValue(), arr.getValue(), a));
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int cx = width / 2;
        int y = height / 2 - 55;
        g.drawCenteredString(font, "PLAN DE VOL", cx, y - 24, 0xFFAA00);
        g.drawString(font, "Départ (ex. LFLL)", cx - 100, y - 10, 0xA0A0A0);
        g.drawString(font, "Arrivée (ex. 27 ou nom de l'aéroport)", cx - 100, y + 28, 0xA0A0A0);
        g.drawString(font, "Altitude de croisière (Y, en blocs)", cx - 100, y + 66, 0xA0A0A0);
        super.render(g, mouseX, mouseY, partialTick);
    }
}
