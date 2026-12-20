package net.skymods.skyatc.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.skymods.skyatc.SkyATC;
import net.skymods.skyatc.data.AtcData;

public final class AtcNetwork {
    private AtcNetwork() {}

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SkyATC.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        CHANNEL.registerMessage(0, AtcSyncPacket.class,
                AtcSyncPacket::encode, AtcSyncPacket::decode, AtcSyncPacket::handle);
        CHANNEL.registerMessage(1, FlightPlanPacket.class,
                FlightPlanPacket::encode, FlightPlanPacket::decode, FlightPlanPacket::handle);
    }

    public static void syncAll(MinecraftServer server) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new AtcSyncPacket(AtcData.get(server)));
    }

    public static void syncTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AtcSyncPacket(AtcData.get(player.server)));
    }
}
