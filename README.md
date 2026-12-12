# Lead Counter (Fabric 1.21.4)

Zeigt die Anzahl der Mobs an, die gerade an deinen Leinen haengen (`Leads: 16`).

## Bauen
1. Einmalig Gradle-Wrapper erzeugen: `gradle wrapper --gradle-version 8.10` (oder das Projekt in IntelliJ oeffnen).
2. `./gradlew build`. Die fertige Jar liegt in `build/libs/`.
3. Jar zusammen mit Fabric API (und optional Mod Menu) in den `mods`-Ordner legen.

## Einstellungen
Mod Menu → Lead Counter, oder direkt `config/leadcounter.json`.
Anzeige ein/aus, Position (8 Ankerpunkte plus X/Y-Versatz), Textfarbe, Textdeckkraft, Groesse, Hintergrund, Ausblenden bei 0.

## Wie gezaehlt wird
Jeden Client-Tick werden alle geladenen Mob-Entities durchlaufen und die gezaehlt, deren Leinen-Halter der lokale Spieler ist (`MobEntity#getHoldingEntity()`). Es gibt keinen Zaehler, der mitlaeuft, daher kann er nicht driften.

## Fox-Hervorhebung
Einstellung "Highlight foxes w/o items" (Mod Menu → Lead Counter). Fuechse ohne Gegenstand im Maul
bekommen einen farbigen Umriss, der durch Waende sichtbar ist. Farbe und Intensitaet sind einstellbar.
Der Schalter ist unabhaengig vom Lead Counter.
Technisch: Mixin auf `Entity#isGlowing` und `Entity#getTeamColorValue`, nur clientseitig.
