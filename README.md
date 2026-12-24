# X-Ray Client 1.2.0

Clientseitige Mod für Minecraft Java **26.3**, Fabric und **Sodium 0.9.4+mc26.3**. Funktioniert im Einzelspieler und beim Verbinden mit Servern, auf denen du X-Ray testen darfst. Die Mod kommt nur in den Minecraft-Client; auf Paper wird kein Mod-Plugin benötigt.

## Installation und Bedienung

1. Installiere Fabric Loader 0.20.1 oder neuer für Minecraft 26.3, Fabric API für 26.3 und Sodium 0.9.4+mc26.3.
2. Lege `xray-client-1.2.0.jar` im Client-Ordner `mods` ab. Alte X-Ray-JARs entfernen; nicht mehrere Versionen gleichzeitig laden.
3. Starte Minecraft mit Fabric und betrete deine Einzelspielerwelt oder einen von dir administrierten bzw. dafür freigegebenen Testserver.
4. **V** schaltet X-Ray um, **B** öffnet die Blockauswahl. Tasten lassen sich in den Steuerungseinstellungen neu belegen.

In der Auswahl nach deutschen Namen (zum Beispiel `Golderz`) oder einer englischen Block-ID (zum Beispiel `gold_ore`) suchen; Treffer anklicken, um sie auszuwählen oder abzuwählen. Die Option „Volle Helligkeit“ und die Blockauswahl werden in `config/singleplayer-xray.json` gespeichert. Vorausgewählt sind Vanilla-Erze, Rohmetallblöcke, antiker Schrott, Truhenvarianten, Spawner und Lava.

## Hinweis zu Paper

Die Mod blendet auf dem Client die Darstellung bereits empfangener und geladener Chunks aus. Sie greift nicht in den Server ein und kann keine Daten sichtbar machen, die der Server gar nicht an den Client sendet. Wenn Paper Anti-Xray Erze maskiert oder durch Gestein ersetzt, zeigt X-Ray diese ersetzten Zustände statt der echten Erze. Für einen aussagekräftigen Test musst du Anti-Xray auf deinem Testserver entsprechend konfigurieren oder deaktivieren. Benutze die Mod nur auf eigenen oder ausdrücklich freigegebenen Servern.

## Quellcode bauen

Java Development Kit 25 wird benötigt. Sodiums Datei `sodium-fabric-0.9.4+mc26.3.jar` als `libs/sodium.jar` im Projekt ablegen; sie wird nicht in die Mod eingebettet. Dann `./gradlew build` (Windows: `gradlew.bat build`) ausführen. Das Ergebnis liegt unter `build/libs/`.

## Prüfstatus

Build mit Java 25, Fabric Loader 0.20.1 und Fabric API 0.170.0+26.3. Vorauswahl, Blockfilter, Helligkeit und Konfigurationsspeicherung wurden geprüft. Der vollständige Grafik- und In-Game-Test war in der Build-Umgebung mangels Grafikunterstützung nicht möglich. Zusätzliche Shader oder Renderer-Mods wurden nicht getestet.
