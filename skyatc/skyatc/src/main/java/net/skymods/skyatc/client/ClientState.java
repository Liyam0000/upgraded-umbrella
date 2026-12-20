package net.skymods.skyatc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.skymods.skyatc.WeatherBridge;
import net.skymods.skyatc.data.Beacon;
import net.skymods.skyatc.data.Runway;
import net.skymods.skyatc.item.AdfReceiverItem;
import net.skymods.skyatc.item.FlightPlanItem;
import net.skymods.skyatc.nav.Geo;
import net.skymods.skyatc.nav.IlsCalculator;
import net.skymods.skyatc.nav.IlsResult;

/**
 * Cinématique de vol calculée côté client à partir du déplacement réel de l'entité
 * (le joueur ou le véhicule qu'il chevauche) : indépendant de tout mod d'avion.
 */
public final class ClientState {
    private ClientState() {}

    public static boolean hudForced;
    public static boolean active;

    private static boolean initialized;
    private static Vec3 pos = Vec3.ZERO;
    private static Vec3 vel = Vec3.ZERO; // blocs / tick, lissée
    private static int counter;

    public static double heading, speedKt, altM, aglM, vsFpm;
    public static IlsResult ils;

    public static boolean hasPlan;
    public static String planDep = "", planArr = "";
    public static int planAlt;

    private static String adfSelected = "";
    public static boolean adfValid;
    public static String adfName = "";
    public static double adfBearing, adfRel, adfDist;

    public static String weatherText;

    public static boolean shouldShow() {
        return active || hudForced;
    }

    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null) return;

        Entity e = p.getRootVehicle();
        Vec3 np = e.position();
        if (!initialized || np.distanceToSqr(pos) > 10000.0) {
            pos = np;
            vel = Vec3.ZERO;
            initialized = true;
        }
        vel = vel.scale(0.8).add(np.subtract(pos).scale(0.2));
        pos = np;

        active = p.getVehicle() != null || p.isFallFlying() || p.getAbilities().flying;

        double hSpeed = Math.sqrt(vel.x * vel.x + vel.z * vel.z) * 20.0; // blocs/s
        speedKt = hSpeed * 1.944;
        heading = hSpeed > 0.8 ? Geo.heading(vel.x, vel.z) : Geo.headingFromYaw(p.getYRot());
        altM = pos.y - 63.0;
        vsFpm = vel.y * 20.0 * 60.0 * 3.28084;
        int gx = Mth.floor(pos.x), gz = Mth.floor(pos.z);
        aglM = Math.max(0.0, pos.y - level.getHeight(Heightmap.Types.MOTION_BLOCKING, gx, gz));

        counter++;
        if (counter % 20 == 1) scan(p, level);

        // ILS : meilleure approche parmi les extrémités équipées
        ils = null;
        if (shouldShow()) {
            double best = Double.MAX_VALUE;
            for (Runway r : ClientData.runways) {
                for (boolean endA : new boolean[] { true, false }) {
                    if (!r.hasIls(endA)) continue;
                    IlsResult res = IlsCalculator.compute(r, endA, pos);
                    if (res != null && res.dist() < best) {
                        best = res.dist();
                        ils = res;
                    }
                }
            }
        }

        // ADF
        adfValid = false;
        if (!adfSelected.isEmpty()) {
            for (Beacon b : ClientData.beacons) {
                if (!b.name.equals(adfSelected)) continue;
                double dx = b.pos.getX() + 0.5 - pos.x, dz = b.pos.getZ() + 0.5 - pos.z;
                adfDist = Math.sqrt(dx * dx + dz * dz);
                adfName = b.name;
                if (adfDist < 5000.0) {
                    adfBearing = Geo.heading(dx, dz);
                    adfRel = Geo.angleDiff(adfBearing, heading);
                    adfValid = true;
                }
                break;
            }
        }
    }

    /** Recherche (toutes les secondes) du plan de vol et du récepteur ADF dans l'inventaire. */
    private static void scan(LocalPlayer p, ClientLevel level) {
        ItemStack plan = ItemStack.EMPTY;
        ItemStack adf = ItemStack.EMPTY;
        List<ItemStack> all = new ArrayList<>(p.getInventory().items);
        all.addAll(p.getInventory().offhand);
        for (ItemStack s : all) {
            if (plan.isEmpty() && s.getItem() instanceof FlightPlanItem) plan = s;
            if (adf.isEmpty() && s.getItem() instanceof AdfReceiverItem) adf = s;
        }

        CompoundTag pt = plan.isEmpty() ? null : plan.getTag();
        hasPlan = pt != null && pt.contains("dep");
        if (hasPlan) {
            planDep = pt.getString("dep");
            planArr = pt.getString("arr");
            planAlt = pt.getInt("alt");
        }

        CompoundTag at = adf.isEmpty() ? null : adf.getTag();
        adfSelected = at == null ? "" : at.getString("beacon");

        weatherText = shouldShow() ? WeatherBridge.describe(level, p.blockPosition()) : null;
    }

    public static double planAltDelta() {
        return planAlt - pos.y;
    }
}
