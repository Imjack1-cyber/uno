Klar. Hier ist ein fertiger Aufbau für einen ca. 15-minütigen Vortrag über euer UNO-Projekt, so formuliert, dass es wie ein Informatik-Schüler aus Jahrgang 11 klingt.

**Vortrag: UNO-Spiel in Java**

**1. Einstieg, ca. 1 Minute**

Heute stelle ich unser Informatikprojekt vor: ein UNO-Spiel, das komplett in Java programmiert wurde. Es läuft nicht mit einer grafischen Oberfläche, sondern über die Konsole. Man kann also im Terminal Karten auswählen, Karten ziehen und gegen andere Spieler oder gegen KI-Spieler spielen.

Das Ziel des Projekts war, die Regeln von UNO in Programmcode umzusetzen und dabei wichtige Konzepte aus der objektorientierten Programmierung zu benutzen, zum Beispiel Klassen, Objekte, Listen, Methoden und eine saubere Aufteilung des Codes.

**2. Was wurde benutzt? ca. 2 Minuten**

Das Projekt wurde mit **Java 21** geschrieben. Als Build-Tool wird **Maven** benutzt. Maven hilft dabei, das Projekt zu kompilieren, Abhängigkeiten zu verwalten und am Ende eine ausführbare `.jar`-Datei zu erstellen.

Zusätzlich wird **Log4j2** verwendet. Das ist eine Logging-Bibliothek. Damit kann das Programm im Hintergrund Informationen ausgeben, zum Beispiel wann das Spiel startet, wann Karten gemischt werden oder welche Aktionen passieren.

Die wichtigsten verwendeten Konzepte sind:

- objektorientierte Programmierung
- `ArrayList` für Kartenstapel und Spielerkarten
- `Scanner` für Konsoleneingaben
- `Random` für KI-Züge und Mischen
- Maven für Projektverwaltung
- ein MVC-ähnlicher Aufbau mit Model, View, Controller und Service

**3. Projektstruktur, ca. 2 Minuten**

Das Projekt ist in mehrere Pakete aufgeteilt:

Im Paket `model` liegen die Datenklassen. Dazu gehören zum Beispiel `Card`, `Player` und `Game`.

Die Klasse `Card` beschreibt eine UNO-Karte. Jede Karte hat eine Farbe, zum Beispiel rot, grün, blau oder gelb, und einen Wert, zum Beispiel `5`, `skip`, `reverse`, `draw_two`, `wild` oder `wild_four`.

Die Klasse `Player` beschreibt einen Spieler. Ein Spieler hat einen Namen, eine Information, ob er menschlich ist oder KI, und eine Hand mit Karten.

Die Klasse `Game` speichert den kompletten Spielzustand. Also: alle Spieler, den Nachziehstapel, den Ablagestapel, wer gerade dran ist, die Spielrichtung, den Gewinner und auch Sonderzustände wie angesammelte Ziehkarten.

Im Paket `view` liegt `CLIView`. Diese Klasse ist für die Konsolenausgabe zuständig. Sie zeigt zum Beispiel das Spielfeld, die Handkarten und Fehlermeldungen an.

Im Paket `controller` liegt `GameController`. Der Controller steuert den Ablauf des Spiels: Wer ist dran? Ist es ein Mensch oder eine KI? Welche Eingabe wurde gemacht?

Im Paket `service` liegen die Spielregeln. Besonders wichtig sind `GameService` und `CardValidationService`.

**4. Start des Spiels, ca. 1 Minute**

Das Programm startet in der Klasse `Uno`. Dort liegt die `main`-Methode.

Beim Start kann man angeben, wie viele menschliche Spieler und wie viele KI-Spieler mitspielen sollen:

```bash
java -jar uno-game.jar <humanPlayers> <aiPlayers>
```

Wenn man keine Werte angibt, startet das Spiel standardmäßig mit 2 menschlichen Spielern und 1 KI-Spieler.

Danach werden die Spieler erstellt, ein `Game`-Objekt wird erzeugt, und der `GameController` startet die Hauptschleife des Spiels.

**5. Wie wird das Kartendeck erstellt? ca. 2 Minuten**

Das Deck wird in `GameService` erstellt. Es orientiert sich am normalen UNO-Deck.

Es gibt vier Farben:

- rot
- grün
- blau
- gelb

Für jede Farbe gibt es Zahlenkarten von 0 bis 9. Die 0 gibt es einmal pro Farbe, die Zahlen 1 bis 9 jeweils zweimal.

Außerdem gibt es Aktionskarten:

- `skip`, also Aussetzen
- `reverse`, also Richtungswechsel
- `draw_two`, also zwei Karten ziehen

Dann gibt es noch Spezialkarten:

- `wild`, also Farbwahl
- `wild_four`, also Farbwahl plus vier Karten ziehen

Das fertige Deck wird mit `Collections.shuffle()` gemischt. Jeder Spieler bekommt am Anfang 7 Karten. Danach wird eine erste Karte auf den Ablagestapel gelegt.

**6. Hauptspielablauf, ca. 2 Minuten**

Nach der Initialisierung läuft das Spiel in einer Schleife.

Solange es keinen Gewinner gibt, passiert immer Folgendes:

1. Das aktuelle Spielfeld wird angezeigt.
2. Das Programm schaut, welcher Spieler dran ist.
3. Wenn es ein menschlicher Spieler ist, wird eine Eingabe erwartet.
4. Wenn es eine KI ist, entscheidet das Programm automatisch.
5. Danach wird der nächste Spieler berechnet.
6. Sobald ein Spieler keine Karten mehr hat, ist das Spiel vorbei.

Menschliche Spieler können in der Konsole verschiedene Eingaben machen:

- eine Zahl, um eine Karte aus der Hand zu spielen
- `d`, um eine Karte zu ziehen
- `h`, um die Hand nochmal anzuzeigen
- `b`, um das Spielfeld nochmal anzuzeigen

Die Karten werden über ihren Index ausgewählt. Wenn also neben einer Karte `[0]` steht, kann man `0` eingeben, um diese Karte zu spielen.

**7. Kartenprüfung und Regeln, ca. 2 Minuten**

Ob eine Karte gespielt werden darf, prüft die Klasse `CardValidationService`.

Eine Karte darf gespielt werden, wenn:

- sie dieselbe Farbe wie die oberste Karte hat
- sie denselben Wert hat
- sie eine Wild-Karte ist
- oder sie zur gewählten Farbe nach einer Wild-Karte passt

Beispiel: Wenn oben eine rote 7 liegt, darf man eine rote Karte oder eine beliebige 7 spielen. Eine Wild-Karte darf immer gespielt werden.

Wenn eine Wild-Karte gespielt wird, muss eine neue Farbe gewählt werden. Diese Farbe wird im `Game` gespeichert, damit die nächste Karte dagegen geprüft werden kann.

**8. Aktionskarten, ca. 2 Minuten**

Das Spiel unterstützt mehrere UNO-Sonderkarten.

Bei `skip` wird der nächste Spieler übersprungen.

Bei `reverse` wird die Spielrichtung umgedreht. Wenn aber nur zwei Spieler mitspielen, funktioniert `reverse` wie `skip`, weil der andere Spieler dadurch übersprungen wird.

Bei `draw_two` wird nicht sofort gezogen, sondern es wird ein Zähler erhöht: `pendingDrawCount`. Das bedeutet, dass die Ziehstrafen gesammelt werden können.

Dasselbe gilt für `wild_four`, nur dass dort vier Karten addiert werden.

Wenn ein Spieler eine Ziehstrafe bekommt, kann er mit einer weiteren Ziehkarte kontern. Wenn er das nicht kann oder nicht macht, muss er alle gesammelten Karten ziehen.

**9. KI-Spieler, ca. 1,5 Minuten**

Die KI ist relativ einfach aufgebaut, aber sie funktioniert.

Sie schaut zuerst, welche Karten aus ihrer Hand spielbar sind. Wenn es gerade eine Ziehstrafe gibt, filtert sie zusätzlich: Dann darf sie nur noch `draw_two` oder `wild_four` spielen.

Wenn sie keine passende Karte hat, zieht sie eine Karte.

Wenn sie mehrere spielbare Karten hat, wählt sie zufällig eine aus.

Bei einer Wild-Karte wählt die KI aber nicht komplett zufällig. Sie schaut, welche Farbe sie am häufigsten auf der Hand hat, und wählt dann diese Farbe. Das ist eine kleine Strategie, weil sie danach wahrscheinlich mehr passende Karten spielen kann.

**10. Gewinner und Spielende, ca. 1 Minute**

Nach jeder gespielten Karte prüft das Programm, ob der aktuelle Spieler noch Karten hat.

Wenn die Hand leer ist, wird dieser Spieler als Gewinner gespeichert. Der Spielstatus wird auf `FINISHED` gesetzt, und die Schleife endet.

Am Ende zeigt `CLIView` den Gewinner in der Konsole an.

**11. Was war interessant oder schwierig? ca. 1 Minute**

Eine Herausforderung war, die UNO-Regeln sauber in Code zu übersetzen. Besonders die Sonderkarten sind etwas komplizierter, weil sie nicht nur eine Karte ablegen, sondern den Spielzustand verändern.

Zum Beispiel muss bei `reverse` die Spielrichtung geändert werden. Bei `draw_two` und `wild_four` müssen Ziehstrafen gesammelt werden. Bei Wild-Karten muss zusätzlich eine gewählte Farbe gespeichert werden.

Interessant war auch die Trennung der Aufgaben im Code. Die Anzeige ist von der Spiellogik getrennt. Dadurch ist der Code übersichtlicher und man könnte später zum Beispiel eine grafische Oberfläche hinzufügen, ohne die kompletten Regeln neu zu schreiben.

**12. Fazit, ca. 1 Minute**

Zusammengefasst ist unser Projekt ein Konsolen-UNO-Spiel in Java. Es benutzt objektorientierte Programmierung, Maven, Log4j2 und eine klare Struktur mit Model, View, Controller und Service.

Das Spiel kann mehrere menschliche Spieler und KI-Spieler verwalten, erstellt ein echtes UNO-Deck, prüft Spielzüge, verarbeitet Sonderkarten und erkennt automatisch den Gewinner.

Eine mögliche Erweiterung wäre eine grafische Oberfläche, ein Netzwerkmodus oder eine bessere KI, die nicht nur zufällig spielt, sondern taktischer entscheidet.

Für ein Schulprojekt zeigt das Programm gut, wie man ein bekanntes Spiel in Klassen, Methoden und Datenstrukturen zerlegen kann.