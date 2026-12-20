# SkyATC (Forge 1.20.1)

Tour de contrôle, pistes, balises radio, ILS simplifié, plans de vol et HUD de vol.
Fonctionne seul ; si **SkyWeather** est installé, la tour affiche le METAR et le vent de face / de travers par piste.

## Blocs et items
| Élément | Rôle |
|---|---|
| Marqueur de piste | Clic droit sur 2 marqueurs → crée une piste (cap, longueur, numéro type « 09/27 »). Casser un marqueur supprime la piste. |
| Antenne ILS | Clic droit → active/désactive l'ILS pour l'extrémité de piste la plus proche (rayon 150 blocs). |
| Balise radio NDB | Enregistrée automatiquement (NDB1, NDB2…). Renomme-la avec une étiquette nommée (clic droit). |
| Tour de contrôle | Clic droit → écran : METAR, pistes, vent de face/travers, ILS, piste en service recommandée. |
| Plan de vol | Clic droit → éditer départ / arrivée / altitude de croisière (Y). Affiché dans le HUD s'il est dans l'inventaire. |
| Récepteur ADF | Clic droit → balise NDB suivante. Dans l'inventaire : relèvement, relatif et distance dans le HUD. |

## HUD de vol (en véhicule, en vol créatif ou en élytres)
Cap, vitesse (kt), altitude (ft, par rapport à Y=63), hauteur sol (AGL), vitesse verticale, ILS (instrument à 2 aiguilles),
ADF, plan de vol, météo. **Touche H** : affichage permanent (modifiable dans les contrôles).

Le HUD calcule tout à partir du **déplacement réel** du joueur ou du véhicule monté (Immersive Vehicles inclus) :
aucune dépendance au mod d'avion.

## ILS (maths)
Seuil = marqueur de l'extrémité, axe = vers l'autre extrémité, pente nominale 3°.
- Localizer : angle latéral par rapport à l'axe (pleine échelle ±5°)
- Glide : angle de pente réel − 3° (pleine échelle ±1,4°)
- Zone utile : 30 à 2500 blocs avant le seuil, dans un cône de ±25°
- « CAPTURE » quand les deux écarts sont faibles

## Commandes (OP niveau 2)
- `/skyatc list` — pistes et balises du monde
- `/skyatc reset` — efface tout

## Compiler
1. Récupère le MDK Forge **1.20.1-47.3.0** (files.minecraftforge.net) et copie ici `gradlew`, `gradlew.bat` et le dossier `gradle/` (ou installe Gradle 8.x).
2. `./gradlew build` → jar dans `build/libs/`.
3. Test : `./gradlew runClient`.

## Limites connues
- Pistes et balises : Overworld uniquement.
- Pas encore de plans de vol « déposés » à la tour (le plan reste un item personnel).
- L'effet du vent/turbulence sur les avions Immersive Vehicles n'est pas branché (à faire côté mod d'avion via `WeatherAPI`).
