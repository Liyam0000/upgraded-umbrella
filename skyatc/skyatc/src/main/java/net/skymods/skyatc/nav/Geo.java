package net.skymods.skyatc.nav;

public final class Geo {
    private Geo() {}

    /** Cap boussole (0 = nord, 90 = est) du vecteur (dx = est, dz = sud). */
    public static double heading(double dx, double dz) {
        double h = Math.toDegrees(Math.atan2(dx, -dz));
        return (h + 360.0) % 360.0;
    }

    /** Cap boussole correspondant à un yaw Minecraft (0 = sud, 90 = ouest). */
    public static double headingFromYaw(float yaw) {
        double r = Math.toRadians(yaw);
        return heading(-Math.sin(r), Math.cos(r));
    }

    public static int runwayNumber(double heading) {
        int n = (int) Math.round(heading / 10.0) % 36;
        return n == 0 ? 36 : n;
    }

    /** Écart signé (to - from) ramené dans [-180, 180]. */
    public static double angleDiff(double to, double from) {
        return ((to - from + 540.0) % 360.0) - 180.0;
    }

    public static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }
}
