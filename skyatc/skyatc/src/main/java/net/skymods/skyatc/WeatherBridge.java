package net.skymods.skyatc;

import java.lang.reflect.Method;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;

/** Lien optionnel (par réflexion) avec SkyWeather : aucun crash si le mod est absent. */
public final class WeatherBridge {
    private WeatherBridge() {}

    private static boolean init;
    private static Method describe;
    private static Method wind;

    private static void init() {
        if (init) return;
        init = true;
        if (!ModList.get().isLoaded("skyweather")) return;
        try {
            Class<?> api = Class.forName("net.skymods.skyweather.api.WeatherAPI");
            describe = api.getMethod("describe", Level.class, BlockPos.class);
            wind = api.getMethod("wind", Level.class, BlockPos.class);
        } catch (Throwable t) {
            describe = null;
            wind = null;
        }
    }

    public static boolean available() {
        init();
        return describe != null;
    }

    /** Texte METAR simplifié, ou null si SkyWeather est absent. */
    public static String describe(Level level, BlockPos pos) {
        init();
        if (describe == null) return null;
        try {
            return (String) describe.invoke(null, level, pos);
        } catch (Throwable t) {
            return null;
        }
    }

    /** {windX, windZ} en blocs/s (direction VERS laquelle souffle le vent), ou null. */
    public static double[] wind(Level level, BlockPos pos) {
        init();
        if (wind == null) return null;
        try {
            return (double[]) wind.invoke(null, level, pos);
        } catch (Throwable t) {
            return null;
        }
    }
}
