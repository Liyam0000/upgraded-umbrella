package net.skymods.skyatc.data;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Pistes et balises du monde (stockées dans l'Overworld). */
public class AtcData extends SavedData {
    public final List<Runway> runways = new ArrayList<>();
    public final List<Beacon> beacons = new ArrayList<>();
    public int nextBeaconId = 1;

    public static AtcData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AtcData::load, AtcData::new, "skyatc");
    }

    public static AtcData load(CompoundTag tag) {
        AtcData d = new AtcData();
        ListTag rl = tag.getList("runways", Tag.TAG_COMPOUND);
        for (int i = 0; i < rl.size(); i++) d.runways.add(Runway.load(rl.getCompound(i)));
        ListTag bl = tag.getList("beacons", Tag.TAG_COMPOUND);
        for (int i = 0; i < bl.size(); i++) d.beacons.add(Beacon.load(bl.getCompound(i)));
        d.nextBeaconId = Math.max(1, tag.getInt("nextBeaconId"));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag rl = new ListTag();
        for (Runway r : runways) rl.add(r.save());
        tag.put("runways", rl);
        ListTag bl = new ListTag();
        for (Beacon b : beacons) bl.add(b.save());
        tag.put("beacons", bl);
        tag.putInt("nextBeaconId", nextBeaconId);
        return tag;
    }

    public Runway addRunway(BlockPos a, BlockPos b) {
        Runway r = new Runway(a, b);
        runways.add(r);
        setDirty();
        return r;
    }

    public void removeRunwaysAt(BlockPos p) {
        if (runways.removeIf(r -> r.a.equals(p) || r.b.equals(p))) setDirty();
    }

    public void clearIlsAt(BlockPos p) {
        for (Runway r : runways) {
            if (p.equals(r.ilsA)) r.ilsA = null;
            if (p.equals(r.ilsB)) r.ilsB = null;
        }
        setDirty();
    }

    public Beacon beaconAt(BlockPos p) {
        for (Beacon b : beacons) if (b.pos.equals(p)) return b;
        return null;
    }

    public Beacon addBeacon(BlockPos p) {
        Beacon b = new Beacon(p, "NDB" + nextBeaconId++);
        beacons.add(b);
        setDirty();
        return b;
    }

    public void removeBeaconAt(BlockPos p) {
        if (beacons.removeIf(b -> b.pos.equals(p))) setDirty();
    }

    public void clearAll() {
        runways.clear();
        beacons.clear();
        nextBeaconId = 1;
        setDirty();
    }
}
