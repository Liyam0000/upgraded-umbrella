package net.skymods.skyatc.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class Beacon {
    public final BlockPos pos;
    public String name;

    public Beacon(BlockPos pos, String name) {
        this.pos = pos.immutable();
        this.name = name;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("pos", pos.asLong());
        t.putString("name", name);
        return t;
    }

    public static Beacon load(CompoundTag t) {
        return new Beacon(BlockPos.of(t.getLong("pos")), t.getString("name"));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeUtf(name, 32);
    }

    public static Beacon decode(FriendlyByteBuf buf) {
        return new Beacon(buf.readBlockPos(), buf.readUtf(32));
    }
}
