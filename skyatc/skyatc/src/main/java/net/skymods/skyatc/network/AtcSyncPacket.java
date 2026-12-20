package net.skymods.skyatc.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.skymods.skyatc.client.ClientData;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Beacon;
import net.skymods.skyatc.data.Runway;

public class AtcSyncPacket {
    private final List<Runway> runways;
    private final List<Beacon> beacons;

    public AtcSyncPacket(AtcData d) {
        this.runways = new ArrayList<>(d.runways);
        this.beacons = new ArrayList<>(d.beacons);
    }

    private AtcSyncPacket(List<Runway> r, List<Beacon> b) {
        this.runways = r;
        this.beacons = b;
    }

    public static void encode(AtcSyncPacket p, FriendlyByteBuf buf) {
        buf.writeVarInt(p.runways.size());
        for (Runway r : p.runways) r.encode(buf);
        buf.writeVarInt(p.beacons.size());
        for (Beacon b : p.beacons) b.encode(buf);
    }

    public static AtcSyncPacket decode(FriendlyByteBuf buf) {
        int rn = buf.readVarInt();
        List<Runway> r = new ArrayList<>();
        for (int i = 0; i < rn; i++) r.add(Runway.decode(buf));
        int bn = buf.readVarInt();
        List<Beacon> b = new ArrayList<>();
        for (int i = 0; i < bn; i++) b.add(Beacon.decode(buf));
        return new AtcSyncPacket(r, b);
    }

    public static void handle(AtcSyncPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientData.set(p.runways, p.beacons)));
        ctx.get().setPacketHandled(true);
    }
}
