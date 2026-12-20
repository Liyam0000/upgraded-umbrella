package net.skymods.skyatc.nav;

import net.skymods.skyatc.data.Runway;

/**
 * Résultat ILS. dist = distance au seuil (blocs), locDeg / gsDeg en degrés,
 * devL / devG normalisés dans [-1, 1] (1 = pleine échelle).
 * locDeg > 0 : l'avion est à DROITE de l'axe. gsDeg : angle de pente réel.
 */
public record IlsResult(Runway runway, boolean endA, double dist, double locDeg, double gsDeg,
                        double devL, double devG, boolean capture) {

    public String endName() {
        return runway.endName(endA);
    }
}
