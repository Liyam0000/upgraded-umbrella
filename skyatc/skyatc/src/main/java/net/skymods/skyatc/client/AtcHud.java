package net.skymods.skyatc.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.skymods.skyatc.nav.IlsResult;

/** HUD de vol : cap, vitesse, altitudes, ILS, ADF, plan de vol, météo. Touche H : affichage permanent. */
public class AtcHud implements IGuiOverlay {

    private record Line(String text, int color) {}

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !ClientState.shouldShow()) return;
        Font font = mc.font;

        List<Line> lines = new ArrayList<>();
        lines.add(new Line(String.format(Locale.ROOT, "HDG %03d°    SPD %d kt",
                Math.round(ClientState.heading) % 360, Math.round(ClientState.speedKt)), 0xFFFFFF));
        lines.add(new Line(String.format(Locale.ROOT, "ALT %d ft    AGL %d m",
                Math.round(ClientState.altM * 3.28084), Math.round(ClientState.aglM)), 0xFFFFFF));
        lines.add(new Line(String.format(Locale.ROOT, "VS %+d ft/min", Math.round(ClientState.vsFpm)), 0xAAAAAA));

        IlsResult ils = ClientState.ils;
        if (ils != null) {
            lines.add(new Line(String.format(Locale.ROOT, "ILS %s    %.1f km%s", ils.endName(), ils.dist() / 1000.0,
                    ils.capture() ? "    CAPTURE" : ""), ils.capture() ? 0x55FF55 : 0xFF55FF));
        }

        if (ClientState.adfValid) {
            lines.add(new Line(String.format(Locale.ROOT, "ADF %s  BRG %03d°  REL %+d°  %.1f km",
                    ClientState.adfName, Math.round(ClientState.adfBearing) % 360,
                    Math.round(ClientState.adfRel), ClientState.adfDist / 1000.0), 0x55FFFF));
        }

        if (ClientState.hasPlan) {
            lines.add(new Line(String.format(Locale.ROOT, "PLAN %s -> %s    Y %d (%+d)",
                    ClientState.planDep, ClientState.planArr, ClientState.planAlt,
                    Math.round(ClientState.planAltDelta())), 0xFFD27F));
        }

        if (ClientState.weatherText != null) {
            lines.add(new Line(ClientState.weatherText, 0xA0C8FF));
        }

        int x = 8, y = 8;
        int textW = 0;
        for (Line l : lines) textW = Math.max(textW, font.width(l.text()));
        int boxW = textW + 10;
        int boxH = lines.size() * 11 + 6;
        g.fill(x - 4, y - 4, x - 4 + boxW, y - 4 + boxH, 0x90000000);

        int ty = y;
        for (Line l : lines) {
            g.drawString(font, l.text(), x, ty, 0xFF000000 | l.color());
            ty += 11;
        }

        if (ils != null) {
            drawIls(g, x - 4, y - 4 + boxH + 4, ils);
        }
    }

    /** Instrument ILS : aiguille verticale = localizer, horizontale = glide. */
    private static void drawIls(GuiGraphics g, int x, int y, IlsResult r) {
        int size = 84;
        int cx = x + size / 2, cy = y + size / 2;
        g.fill(x, y, x + size, y + size, 0xA0101820);
        g.renderOutline(x, y, size, size, 0xFF808080);

        for (int i = -2; i <= 2; i++) {
            if (i == 0) continue;
            g.fill(cx + i * 16 - 1, cy - 1, cx + i * 16 + 1, cy + 1, 0xFFB0B0B0);
            g.fill(cx - 1, cy + i * 16 - 1, cx + 1, cy + i * 16 + 1, 0xFFB0B0B0);
        }

        int half = 34;
        int nx = cx - (int) Math.round(r.devL() * half); // avion à droite -> aiguille à gauche
        int ny = cy + (int) Math.round(r.devG() * half); // avion au-dessus -> aiguille en dessous
        int col = r.capture() ? 0xFF55FF55 : 0xFFFF55FF;
        g.fill(nx - 1, y + 4, nx + 1, y + size - 4, col);
        g.fill(x + 4, ny - 1, x + size - 4, ny + 1, col);
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
    }
}
