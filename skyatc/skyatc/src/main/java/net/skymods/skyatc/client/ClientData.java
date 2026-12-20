package net.skymods.skyatc.client;

import java.util.List;

import net.skymods.skyatc.data.Beacon;
import net.skymods.skyatc.data.Runway;

/** Copie client des pistes et balises (synchronisée par le serveur). */
public final class ClientData {
    private ClientData() {}

    public static List<Runway> runways = List.of();
    public static List<Beacon> beacons = List.of();

    public static void set(List<Runway> r, List<Beacon> b) {
        runways = r;
        beacons = b;
    }

    public static void clear() {
        runways = List.of();
        beacons = List.of();
    }
}
