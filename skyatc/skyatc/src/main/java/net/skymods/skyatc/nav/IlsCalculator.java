package net.skymods.skyatc.nav;

import net.minecraft.world.phys.Vec3;
import net.skymods.skyatc.data.Runway;

public final class IlsCalculator {
    private IlsCalculator() {}

    public static final double GS_ANGLE = 3.0;    // pente nominale (°)
    public static final double LOC_FULL = 5.0;    // pleine échelle localizer (°)
    public static final double GS_FULL = 1.4;     // pleine échelle glide (°)
    public static final double MIN_DIST = 30.0;
    public static final double MAX_DIST = 2500.0;

    /** Retourne null si l'avion n'est pas dans le cône d'approche de cette extrémité. */
    public static IlsResult compute(Runway r, boolean endA, Vec3 pos) {
        Vec3 thr = r.threshold(endA);
        Vec3 opp = r.threshold(!endA);
        double dx = opp.x - thr.x, dz = opp.z - thr.z;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0) return null;
        dx /= len;
        dz /= len;

        double rx = pos.x - thr.x, rz = pos.z - thr.z;
        double along = rx * dx + rz * dz;          // < 0 : avant le seuil (en approche)
        double lateral = rx * (-dz) + rz * dx;     // > 0 : à droite de l'axe
        double dist = -along;
        if (dist < MIN_DIST || dist > MAX_DIST) return null;

        double locDeg = Math.toDegrees(Math.atan2(lateral, dist));
        if (Math.abs(locDeg) > 25.0) return null;

        double gsDeg = Math.toDegrees(Math.atan2(pos.y - thr.y, dist));
        if (gsDeg < -2.0 || gsDeg > 15.0) return null;

        double devL = Geo.clamp(locDeg / LOC_FULL, -1.0, 1.0);
        double devG = Geo.clamp((gsDeg - GS_ANGLE) / GS_FULL, -1.0, 1.0);
        boolean capture = Math.abs(locDeg) < LOC_FULL * 0.4 && Math.abs(gsDeg - GS_ANGLE) < GS_FULL * 0.4;
        return new IlsResult(r, endA, dist, locDeg, gsDeg, devL, devG, capture);
    }
}
