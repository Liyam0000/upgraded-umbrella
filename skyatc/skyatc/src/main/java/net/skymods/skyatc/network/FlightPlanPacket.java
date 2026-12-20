package net.skymods.skyatc.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.skymods.skyatc.item.FlightPlanItem;

/** Client → serveur : enregistre le plan de vol dans l'item tenu en main. */
public class FlightPlanPacket {
    private final boolean mainHand;
    private final String dep;
    private final String arr;
    private final int alt;

    public FlightPlanPacket(boolean mainHand, String dep, String arr, int alt) {
        this.mainHand = mainHand;
        this.dep = dep;
        this.arr = arr;
        this.alt = alt;
    }

    public static void encode(FlightPlanPacket p, FriendlyByteBuf buf) {
        buf.writeBoolean(p.mainHand);
        buf.writeUtf(p.dep, 16);
        buf.writeUtf(p.arr, 16);
        buf.writeVarInt(p.alt);
    }

    public static FlightPlanPacket decode(FriendlyByteBuf buf) {
        return new FlightPlanPacket(buf.readBoolean(), buf.readUtf(16), buf.readUtf(16), buf.readVarInt());
    }

    public static void handle(FlightPlanPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sp = ctx.get().getSender();
            if (sp == null) return;
            ItemStack st = sp.getItemInHand(p.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            if (st.getItem() instanceof FlightPlanItem) {
                st.getOrCreateTag().putString("dep", p.dep.trim());
                st.getOrCreateTag().putString("arr", p.arr.trim());
                st.getOrCreateTag().putInt("alt", Math.max(0, Math.min(p.alt, 2000)));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
