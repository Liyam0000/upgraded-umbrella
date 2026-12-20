package net.skymods.skyatc.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.skymods.skyatc.nav.Geo;

public class Runway {
    public final BlockPos a;
    public final BlockPos b;
    /** Position de l'antenne ILS (null = pas d'ILS). Côté client : BlockPos.ZERO si ILS actif. */
    public BlockPos ilsA;
    public BlockPos ilsB;

    public Runway(BlockPos a, BlockPos b) {
        this.a = a.immutable();
        this.b = b.immutable();
    }

    public double length() {
        double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    public double headingAB() {
        return Geo.heading(b.getX() - a.getX(), b.getZ() - a.getZ());
    }

    public double headingBA() {
        return (headingAB() + 180.0) % 360.0;
    }

    public double heading(boolean endA) {
        return endA ? headingAB() : headingBA();
    }

    public int number(boolean endA) {
        return Geo.runwayNumber(heading(endA));
    }

    public String endName(boolean endA) {
        return String.format("%02d", number(endA));
    }

    public String name() {
        int n1 = number(true), n2 = number(false);
        return n1 <= n2 ? String.format("%02d/%02d", n1, n2) : String.format("%02d/%02d", n2, n1);
    }

    /** Seuil de piste = position du marqueur de cette extrémité. */
    public Vec3 threshold(boolean endA) {
        BlockPos p = endA ? a : b;
        return new Vec3(p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5);
    }

    public boolean hasIls(boolean endA) {
        return (endA ? ilsA : ilsB) != null;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("a", a.asLong());
        t.putLong("b", b.asLong());
        if (ilsA != null) t.putLong("ilsA", ilsA.asLong());
        if (ilsB != null) t.putLong("ilsB", ilsB.asLong());
        return t;
    }

    public static Runway load(CompoundTag t) {
        Runway r = new Runway(BlockPos.of(t.getLong("a")), BlockPos.of(t.getLong("b")));
        if (t.contains("ilsA")) r.ilsA = BlockPos.of(t.getLong("ilsA"));
        if (t.contains("ilsB")) r.ilsB = BlockPos.of(t.getLong("ilsB"));
        return r;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(a);
        buf.writeBlockPos(b);
        buf.writeBoolean(ilsA != null);
        buf.writeBoolean(ilsB != null);
    }

    public static Runway decode(FriendlyByteBuf buf) {
        Runway r = new Runway(buf.readBlockPos(), buf.readBlockPos());
        if (buf.readBoolean()) r.ilsA = BlockPos.ZERO;
        if (buf.readBoolean()) r.ilsB = BlockPos.ZERO;
        return r;
    }
}
