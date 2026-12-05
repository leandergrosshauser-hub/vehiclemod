# Vehicle Mod (Fabric 1.21.1)

Bauen:
1. JDK 21 installieren
2. Im Ordner `gradle wrapper --gradle-version 8.10.2` ausfuehren (oder gradlew + gradle-Ordner aus der Fabric-Example-Mod kopieren)
3. `./gradlew build`  ->  fertige Mod in `build/libs/vehiclemod-1.0.0.jar`
4. Zum Testen: `./gradlew runClient`

Steuerung: Rechtsklick = einsteigen, W/S = Gas/Bremse/Rueckwaerts, A/D = lenken, Shift = aussteigen, Fahrzeug schlagen = einsammeln.
Fahrzeuge findest du im Kreativ-Tab "Fahrzeuge".

Anhaenger: Item auf den Boden setzen, dann in der Naehe eines LKW rechtsklicken = ankoppeln, nochmal rechtsklicken = abkoppeln.
Typen: Container, Holz, Tank, Heu, Kies, Kisten.

Tasten (aenderbar in den Steuerungs-Einstellungen): H = Hupe, G = Licht an/aus (nur als Fahrer).
Alle Fahrzeuge und Anhaenger sind im Survival craftbar (Rezepte unter data/vehiclemod/recipe).
