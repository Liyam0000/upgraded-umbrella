package net.skymods.skyatc.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.skymods.skyatc.WeatherBridge;
import net.skymods.skyatc.data.Runway;

/** Écran de la tour de contrôle : météo, pistes, composantes de vent, ILS, piste en service. */
public class TowerScreen extends Screen {
    private static final double KT = 1.944;

    private record Line(String text, int color) {}

    private final BlockPos towerPos;
    private final List<Line> lines = new ArrayList<>();

    public TowerScreen(BlockPos towerPos) {
        super(Component.literal("Tour de contrôle"));
        this.towerPos = towerPos;
    }

    @Override
    protected void init() {
        super.init();
        buildLines();
    }

    private void buildLines() {
        lines.clear();
        Level level = Minecraft.getInstance().level;
        lines.add(new Line("TOUR DE CONTRÔLE", 0xFFAA00));

        double[] wind = level == null ? null : WeatherBridge.wind(level, towerPos);
        String metar = level == null ? null : WeatherBridge.describe(level, towerPos);
        lines.add(new Line(metar != null ? "METAR : " + metar : "Météo : SkyWeather non installé", 0xA0C8FF));
        lines.add(new Line("", 0xFFFFFF));

        List<Runway> runways = ClientData.runways;
        if (runways.isEmpty()) {
            lines.add(new Line("Aucune piste enregistrée.", 0xFF8080));
            lines.add(new Line("Clique sur deux marqueurs de piste pour en créer une.", 0xAAAAAA));
        }

        String bestEnd = null;
        double bestHead = -Double.MAX_VALUE;
        int shown = 0;
        for (Runway r : runways) {
            if (shown++ >= 8) break;
            lines.add(new Line("Piste " + r.name() + "  -  " + (int) r.length() + " m", 0xFFFFFF));
            for (boolean endA : new boolean[] { true, false }) {
                StringBuilder sb = new StringBuilder();
                sb.append("   ").append(r.endName(endA)).append("   cap ")
                  .append(String.format(Locale.ROOT, "%03d", Math.round(r.heading(endA)) % 360)).append("°");
                if (wind != null) {
                    Vec3 thr = r.threshold(endA), opp = r.threshold(!endA);
                    double dx = opp.x - thr.x, dz = opp.z - thr.z;
                    double len = Math.sqrt(dx * dx + dz * dz);
                    if (len > 0.001) {
                        dx /= len;
                        dz /= len;
                        double head = -(wind[0] * dx + wind[1] * dz) * KT;
                        double cross = (wind[0] * (-dz) + wind[1] * dx) * KT;
                        sb.append(String.format(Locale.ROOT, "   vent de face %+d kt   travers %d kt %s",
                                Math.round(head), Math.round(Math.abs(cross)),
                                cross > 0 ? "(de gauche)" : "(de droite)"));
                        if (head > bestHead) {
                            bestHead = head;
                            bestEnd = r.endName(endA);
                        }
                    }
                }
                sb.append(r.hasIls(endA) ? "   ILS" : "   sans ILS");
                lines.add(new Line(sb.toString(), r.hasIls(endA) ? 0x9FE89F : 0xD0D0D0));
            }
        }

        if (bestEnd != null) {
            lines.add(new Line("", 0xFFFFFF));
            lines.add(new Line("Piste en service recommandée : " + bestEnd, 0x55FF55));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int maxW = 0;
        for (Line l : lines) maxW = Math.max(maxW, font.width(l.text()));
        int boxW = maxW + 24;
        int boxH = lines.size() * 11 + 20;
        int x = (width - boxW) / 2;
        int y = Math.max(10, (height - boxH) / 2);
        g.fill(x, y, x + boxW, y + boxH, 0xC0101820);
        g.renderOutline(x, y, boxW, boxH, 0xFF808080);

        int ty = y + 10;
        for (Line l : lines) {
            g.drawString(font, l.text(), x + 12, ty, 0xFF000000 | l.color());
            ty += 11;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
