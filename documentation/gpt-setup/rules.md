# 4.1 Spielende und Spielziel
An einer Partie nehmen mindestens zwei Spielende und maximal sieben Spielende teil.
Das können spielende Personen oder KIs sein. Spielende verkörpern einen Charakter aus Marius’
Welt und versucht, die Alleinherrschaft über das ganze Reich zu erlangen. Dabei bekommen alle
Spielenden den Namen und das Aussehen eines Charakters zugeordnet (z.B. Marius oder Luis) mit
einer dominanter Farbe für seine Flaggen, Einheiten und die von ihm beherrschten Gebiete.

# 4.2 Siegbedingungen
Jede Partie endet mit einem eindeutigen Siegenden. Es gewinnt die Partei, die am Ende einer
Runde eine der folgenden Bedingungen erfüllt (in Reihenfolge der Priorität):
1. Die spielende Person beherrscht alle Gebiete oder alle Gebiete, die nicht neutral sind.
   Wenn die maximale Rundenanzahl erreicht ist gelten folgende Siegbedingungen:
1. Die spielende Person siegt, der die meisten Gebiete beherrscht.
2. Bei Gebiete-Gleichstand gewinnt die spielende Person, die mehr Spielsteine (Einheiten) besitzt.
3. Bei Einheiten-Gleichstand gewinnt der die spielende Person, die mehr Goldmünzen besitzt.
4. Bei Goldmünzen-Gleichstand entscheidet ein beliebiger Algorithmus die siegende Person.
   Da jede Partie immer eine eindeutige gewinnende Person haben soll, muss der Server sicherstellen,
   dass durch die Gewinnbedingungen genau eine Person gewinnt.

# 4.3 Landkarte und Gebiete
Das Spiel findet auf einer Landkarte statt, die in aneinander grenzende Gebiete unterteilt ist. Die
Karte stellt eine von Wasser umgebene, zusammenhängende Landmasse dar, wobei nur das Land in
Gebiete unterteilt ist. Für die Topologie gilt, dass jedes Gebiet mindestens ein und höchstens sieben
Nachbargebiete hat.

## Eigenschaften von Gebieten
Jedes Gebiet hat eines von fünf verschiedenen Terrains (Geländetypen):
• Wiese
• Gewässer
• Lava
• Wüste
• Schnee
• Giftwald

Die verschiedenen Terrains beeinflussen den Terrainmodifikator von Einheiten für einen Kampf
zwischen zwei Parteien. Wiesenland bietet Vorteile für Koobras, da diese Spezialeinheit dort besonders
gut mit ihrem Panzer kämpfen können. Toasts sind besser für Gewässergegenden geeignet als die
anderen Einheitentypen, da diese die besten Schwimmer unter den Einheiten sind. In der Wüste
sind besonders die Dumbas besonders gute Kämpfer, da diese aufgrund ihres geringen Gewichtes
nicht im Sand versinken und durch ihres Aussehens gut vor der Sonne geschützt sind. Jedoch können
auch anhand der Terreinart der Gefahrenfaktor ansteigen, hier ist besonders das Lavaland sehr
strapazierend für die Einheiten.
Zudem kann ein Gebiet eine Goldmine beinhalten, was bedeutet dass die Einnahmen in einem
Gebiet höher sind, da dort mehr Münzen vorhanden sind.
Ein Gebiet kann entweder neutral sein, das heißt, es gehört keiner spielenden Person, oder es wird
von einer spielenden Person beherrscht. Ein Gebiet, unabhängig von der Terrainart, wird erst
beherrscht, wenn eine bestimmte Anzahl an Einheiten einer spielenden Person dort angesiedelt sind.
Gebiete mit einer Goldmine erfordern mehr Einheiten zur Einnahme. Wenn mehrere Spielende
Einheiten in einem Gebiet haben, gehört das Gebiet der spielenden Person mit den meisten Einheiten
in diesem Gebiet. Die zugehörigen Gebiete werden durch eine Flagge des Charakters repräsentiert.
Wenn ein Gebiet von einer spielenden Person beherrscht wird, erhält diese jede Runde eine bestimmte
Summe an Goldmünzen. Diese Summe ist für alle Terrainarten gleich, wird jedoch durch das
Vorhandensein einer Goldmine im Gebiet erhöht.
Der Giftwald ist ein weiterer Terraintyp, der wie jeder andere Terraintyp zu betrachten ist.

# 4.5 Einheiten
Im Spiel gibt es verschiedene Einheiten. Es gibt drei Einheitentypen:
• Toasts
• Dumbas
• Koobras

Jede Einheit (ein Spielstein) ist von einem dieser drei Typen. Alle Einheiten werden durch deutlich
unterscheidbare Spielsteine dargestellt, die in Gebieten stehen und die Farbe des jeweiligen
Spielers repräsentieren. Die drei verschiedenen Einheitentypen sollen auch voneinander optisch
auseinandergehalten werden können. Dabei sind die Toasts menschenartige Wesen die sich besonders
durch ihren großen Kopf auszeichnen. Dumbas hingegen sind eher pilzartige Charaktere ohne Arme,
die sich mit kleinen Beinen fortbewegen. Die Spezialeinheit die Koobras sind Krieger, mit vielen
Eigenschaften, jedoch besonders auffällig ist der schildkröten-ähnliche Kopf und der harte Panzer am
Rücken. Alle diese Einheiten haben verschiedene Terrainmodifikatoren, die später noch genauer
erklärt werden. Jede dieser Einheiten kostet einen bestimmten ganzzahligen Betrag an Goldmünzen für die Rekrutierung 
und verlangt jede Runde Ausgaben für den Unterhalt. Zusätzlich hat jede Einheit eine
bestimmte Kampfstärke. Tabelle 1 zeigt beispielhafte Werte. Diese Werte können für jede Partie
in der Partie-Konfiguration eingestellt werden.

Tabelle 1: 

| Einheit | Rekrutierungskosten | Unterhaltskosten | Kampfstärke |
|---------|---------------------|------------------|-------------|
| Toasts  | 2                   | 1                | 5           |
| Dumbas  | 3                   | 2                | 6           |
| Koobras | 4                   | 3                | 7           |

## 4.5.1 Desertieren
Das Desertieren der Einheiten erfolgt in der Abschlussphase, falls der Unterhalt der Einheiten nicht
gezahlt werden kann. Dabei desertiert immer ein gewisser Prozentsatz der Einheitentypen, der in der
Konfigurationsdatei festgelegt wird. Die Anzahl wird wie folgt berechnet: 
Einheitengesamtzahl(Typ)*Prozentzahl = Anzahl. 

Die berechnete Anzahl wird dann benutzt, um zufällig auf der Karte
Einheiten einzeln aus Gebieten desertieren zu lassen.

Beispiel: Team A hat 30 Toasts, 50 Dumbas und 100 Koobras hat der Karte. Da Team A nicht für
die Kosten der Einheiten aufkommen konnte, desertieren die Einheiten des Teams. Dabei desertieren
25% der Toasts, 30% der Dumbas und 50% der Koobras. Das heißt über die Karte verteilt müssen 7
Toasts, 15 Dumbas und 50 Koobras desertieren.

# 4.6 Runden und Spielphasen
Das Spiel läuft in Runden ab, die in aufeinanderfolgende Spielphasen unterteilt sind. Die Runden
werden ab 1 gezählt. Die Spielphasen einer Runde sind, in Reihenfolge, folgende:
1. Versorgungsphase
2. Rekrutierungsphase
3. Bewegungsphase 
4. Kampfphase
5. Abschlussphase

In den Runden treffen die Spielenden parallel und verdeckt Entscheidungen und legen ihre
Aktionen für diese Phase fest. Anschließend werden die Spielphasen vom Server abgewickelt, indem
die Aktionen der Spielenden umgesetzt werden.
Zu Beginn einer Partie hat jede spielende Person immer ein Startgebiet, das vom Server zugewiesen
wird. Zusätzlich erhält jede spielende Person eine festgelegte Anzahl an Einheiten und Goldmünzen.

## 4.6.1 Versorgungsphase
Für jedes Gebiet wird in der Partie-Konfiguration festgelegt, welches Einkommen die spielende
Person pro Runde daraus bezieht. Das Einkommen ist eine ganze Zahl und wird in der graphischen
Darstellung durch Goldmünzen repräsentiert.
In der Versorgungsphase einer Runde wird für jede spielende Person das Einkommen von allen
Gebieten, die sie kontrolliert, aufsummiert. Jede Person hat einen Vorrat an Goldmünzen. Das
aktuelle Einkommen wird zu diesem Vorrat hinzugefügt.
Dann wird für jede Einheit entsprechend ihrer Unterhaltskosten ein Betrag vom Vorrat abgezogen.
Falls der Vorrat dabei auf einen negativen Wert sinkt, wird er auf 0 gesetzt. Ein solcher erschöpfter
Vorrat wirkt sich demoralisierend auf die Einheiten aus. Dies kann dazu führen, dass die Einheiten
möglicherweise desertieren wollen und am Ende der Runde mit einer in der Partie-Konfiguration
festgelegten Wahrscheinlichkeit aus dem Spiel entfernt werden. Falls die Einheiten exakt gezahlt
werden können, kommt es nicht zum desertieren der Einheiten.
Der aktuelle Golzmünzen Vorrat der Spielenden kann von den anderen gesehen werden.

## 4.6.2 Rekrutierungsphase
In der Rekrutierungsphase können die Spielenden neue Einheiten in von ihnen kontrollierten
Gebieten aufstellen. Dazu müssen sie in einen genügend großen Vorrat an Goldmünzen haben,
um die Rekrutierungskosten der gewählten Einheiten bezahlen zu können. Zusätzlich gibt es
eine maximale Anzahl von Einheiten die pro Gebiet stationiert sein dürfen, welche in der PartieKonfiguration definiert ist.
In jedem Gebiet mit einer Goldmine höchstens eine etwas größere Anzahl von Einheiten. Die
konkreten Werte werden in der Partie-Konfiguration definiert.

## 4.6.3 Bewegungsphase
In der Bewegungsphase einer Runde entscheiden die Spielenden für jede ihrer Einheiten individuell
ob sie sich bewegen soll oder in ihrem gegenwärtigen Gebiet stehen bleibt. Die gewünschten
Bewegungen werden pro spielender Person verdeckt gewählt. Einheiten können in ein direkt
angrenzendes Gebiet marschieren. Bei der Abwicklung der Bewegungsphase werden die Einheiten
entsprechend versetzt.

## 4.6.4 Kampfphase
In der Kampfphase können die Spielenden für jedes Gebiet entscheiden, ob sie mit der Gesamtheit
der eigenen Einheiten dort die gesamten Einheiten eines anderen Spielenden angreifen
wollen. Eine Gesamteinheit der eigenen Einheiten wird im folgenden Verlauf als Armee eines
Spielenden beschrieben. Spielende können nicht mehrere andere Spielende gleichzeitig in einem
Gebiet angreifen.
In einem Gebiet können Einheiten von beliebig vielen Spielenden stationiert sein. Eine Armee
greift immer nur eine andere Armee an und die Angriffe erfolgen immer in einer bestimmten
Reihenfolge. Eine Armee kann jedoch beliebig oft angegriffen werden. Der Algorithmus 1 beschreibt
die Abwicklung der Kampfphase für ein Gebiet durch den Server.
Eine Kampfphase für ein Gebiet besteht immer aus mehreren Kämpfen, wobei die Kämpfe nacheinander stattfinden. Jede Armee die einen Angriff starten will, wird für einen Kampf als Angreifer
berücksichtigt. Um den ersten Angreifer zu ermitteln bestimmt der Algorithmus die Armee von
allen Angreifern, die die geringste Armeestärke hat. Die Armeestärke errechnet sich hierbei wie
im Code beschrieben durch die Anzahl der Einheiten, ihrer Kampfstärke und ihrem Terrainmodifikator. Falls zwei Armeen die gleiche Armeestärke haben, wird die Reihenfolge der Charakter (siehe
4.4) benutzt. Der Angreifer kämpft nun gegen die Armee, die er angreifen wollte, und diese wird
als Verteidiger betitelt wird. Der Verteidiger bekommt im Kampf einen Bonus, der im Code als
Verteidigungsfaktor beschrieben ist. Durch den Betrag zwischen der Armeestärke des Angreifers
und des Verteidigers kann nun ein Verlust der beiden Armeen berechnet werden. Hierbei wird ein
Verlust durch einen Gewinner- bzw. Verliererfaktor und dem Gefahrenfaktor des Terrains
modifiziert. Um etwas Spielraum für den Zufall zu lassen, wird eine Dreiecksverteilung über die
Verluste gerechnet. Zum Abschluss werden die Verluste in den Einheitenverlust umgerechnet. Hier
soll ein Round-Robin Verfahren verwendet werden, das beginnend bei den stärksten Einheiten
die Einheiten nacheinander aus der Armee entfernt und den Verlust reduziert. Dies wird solange
gemacht bis keine Einheiten mehr entfernt werden können. Dabei werden alle Faktoren, die keinen
bestimmten Wert besitzen in der Partie-Konfiguration festgelegt, das beinhaltet hier Einheitenstärke,
Terrainmodifikatoren, Verteidigerfaktor Gewinnerfaktor, Verliererfaktor sowie den Gefahrenfaktor je nach Terraintyp.

Pseudo Code:
```
def Armeestärke(n_toasts, n_dumbas, n_koobras, gebiet) :
    return n_toasts * Kampfstärke (toasts) * Terrainmodifikator (gebiet, toasts) +
    n_dumbas * Kampfstärke (dumbas) * Terrainmodifikator (gebiet, dumbas) +
    n_koobras * Kampfstärke (koobras) * Terrainmodifikator (gebiet, koobras)
    
def verlustEinheiten(armeeverlust, armee) :
    Entferne Einheiten aus der Armee nach einem Round-Robin-Prinzip (Stark zu Schwach)
    und ziehe die Kampfstärke vom Armeeverlust ab. Mache dies solange bis die Armee
    keine Einheiten mehr besitzt oder der Armeeverlust einen Wert kleiner als die
    geringste Kampfstärke der Einheiten erreicht. Dabei ist natürlich zu beachten,
    das jeder Einheitentyp nur so oft abgezogen werden kann, wie dieser vorhanden ist.
    
let armeeAngreiferListe = Alle Armeen die einen Angriff durchführen wollen.

while armeeAngreiferListe.isNotEmpty() :
    # Sortiere die Liste und nimm die schwächste Armee als Angreifer
    armeeAngreiferListe = armeeAngreiferListe.sort(Armeestärke, aufsteigend)
    
    let angreifer = armeeAngreiferListe.pop()
    let verteidiger = Armee die angegriffen wird
    
    # Errechne die Armeestärke von beiden Armeen
    let angreiferStärke = Armeestärke(angreifer)
    let verteidigerStärke = Armeestärke(verteidiger) * Verteidigungsfaktor
    let betrag = angreiferStärke - verteidigerStärke
    
    # Dieser Fall spiegelt einen Angreifer wider, der stärker ist als der Verteidiger,
    # und somit der Angreifer den Gewinnerfaktor erhält.
    if( betrag > 0 ) :
    let angreiferverlust = (gewinnerfaktor - (betrag/angreiferStärke) *
        gewinnerfaktor) * angreiferStärke * gefahrenfaktor (gebiet)
    let verteidigerverlust = (verliererfaktor + (betrag/verteidigerStärke) *
        (1-verliererfaktor)) * verteidigerStärke * gefahrenfaktor (gebiet)
        
    # Dieser Fall spiegelt einen Verteidiger wider, der stärker ist als der Angreifer,
    # und somit der Verteidiger den Gewinnerfaktor erhält.
    else :
        betrag = betrag * -1
        let angreiferverlust = (verliererfaktor + (betrag/angreiferStärke) *
            (1-verliererfaktor)) * angreiferStärke * gefahrenfaktor
        let verteidigerverlust = (gewinnerfaktor - (betrag/verteidigerStärke) *
            gewinnerfaktor) * verteidigerStärke * gefahrenfaktor
            
# Verluste werden durch eine Zufallsverteilung reduziert
angreiferverlust = dreiecksverteilung(a=angreiferverlust/2,
    b=angreiferverlust, c=angreiferverlust)
verteidigerverlust = dreiecksverteilung(a=verteidigerverlust/2,
    b=verteidigerverlust, c=verteidigerverlust)
# Round Robin zur Berechnung der einzelnen Einheitenverluste
verlustEinheiten(angreiferverlust, angreifer)
verlustEinheiten(verteidigerverlust, verteidiger)
```

Tabelle 3 zeigt beispielhafte Werte für die Terrainmodifikatoren, eine Verstärkung der Einheit
beim Kampf in einem Gebiet mit Terraintyp Lava. Jede Einheit hat Stärken und Schwächen, je nach
Terrain, in dem sie kämpft. Die konkreten Werte für Terrainmodifikatoren, für jede Terrainart
werden in der Partie-Konfiguration festgelegt. Über diese Parameter (ähnlich wie bei Werten für
Einkommen) kann beeinflusst werden, wie lange eine Partie dauert.
Im Folgenden ist eine Auflistung der Stärken der Einheiten anhand der verschiedenen Terraintypen:

Tabelle 2:

| Terrain  | Stärke 1 | Stärke 2 | Stärke 3 |
|----------|----------|----------|----------|
| Wiese    | Dumbas   | Toasts   | Koobras  |
| Gewässer | Dumbas   | Koobras  | Toasts   |
| Lava     | Toasts   | Dumbas   | Koobras  |
| Wüste    | Toasts   | Koobras  | Dumbas   |
| Schnee   | Koobras  | Toasts   | Dumbas   |
| Giftwald | Dumbas   | Koobras  | Toasts   |


Tabelle 3:

| Terrain: Lava      | Toasts | Dumbas | Koobras |
|--------------------|--------|--------|---------|
| Terrainmodifikator | 0.9    | 1.0    | 1.1     |

Ein Beispiel für einen Kampf zwischen zwei spielenden Personen könnte wie folgt aussehen:

```
Armee A: Angreifer
10 Toasts, 5 Dumbas und 3 Koobras
Armee B: Verteidiger
6 Toasts, 7 Dumbas und 2 Koobras
Gebiet: Lava
Armeestärke = Anzahl Toasts * Kampfstärke Toasts * Terrainmodifikator Toasts Lava +
Anzahl Dumbas * Kampfstärke Dumbas * Terrainmodifikator Dumbas Lava +
Anzahl Koobras * Kampfstärke Koobras * Terrainmodifikator Koobras Lava
ArmeestaerkeA = 10 ∗ 5 ∗ 0.9 + 5 ∗ 6 ∗ 1.0 + 3 ∗ 7 ∗ 1.1 = 98.1
ArmeestaerkeB = (6 ∗ 5 ∗ 0.9 + 7 ∗ 6 ∗ 1.0 + 2 ∗ 7 ∗ 1.1) ∗ 1.1 = 92.84
Armee A gewinnt den Kampf mit einem Betrag von 5.26.
Angreiferverlust weil Betrag positiv mit Gewinnerfaktor 0.4:
(0.4 − (5.26/98.1) ∗ 0.4) ∗ 98.1 ∗ 1.2 = 44.56
Verteidigerverlust mit Verliererfaktor 0.6:
(0.6 + (5.26/92.84) ∗ (1 − 0.6)) ∗ 92.84 ∗ 1.2 = 69.37
Dreiecksverteilung mit Angreiferverlust:
a=22.28, b=c=44.56 neuer Wert = 41.5
Dreiecksverteilung mit Verteidigerverlust:
a=34.69, b=c=69.37 neuer Wert = 65.8
Round Robin nur Exemplarisch für Armee B:
65.8 - 7
58.8 - 6
52.8 - 5
47.8 - 7
usw. führt am Ende zu Verlust 2 Koobras, 5 Dumbas und 4 Toasts mit Rest 1.8
Armee A nach Kampf:
7 Toasts, 3 Dumbas und 1 Koobras
Armee B nach Kampf:
2 Toasts, 2 Dumbas und 0 Koobras
```

## 4.6.5 Abschlussphase
In der Abschlussphase wickelt der Server einige Regeln ab, und prüft danach eine Reihe von
Bedingungen auf Erfüllung:
1. Falls eine spielende Person durch eigenen Wunsch oder durch Disqualifikation aus dem Spiel
   ausgeschieden ist, so bleiben alle Einheiten auf der Karte bestehen und die spielende Person
   wird wie eine spielende Person ohne Eingaben behandelt.
2. Einheiten desertieren aufgrund von Vorratsmangel
3. Eroberungen von Gebieten
4. Eintritt von Siegbedingungen
   Ein Gebiet ist entweder neutral oder wird von einem Spielenden beherrscht. Außerdem kann ein
   Gebiet mit einer Goldmine besiedelt sein. Für die Eroberung von Gebieten gelten folgende
   Regeln:
   • Ein Gebiet wird eingenommen wenn die in der Partie-Konfiguration festgelegte Mindestanzahl
   von Einheiten, die nötig ist um das Gebiet einzunehmen, erreicht ist.
   • Ein Gebiet kann eine Goldmine besitzen, wodurch der Spielende eine höhere Anzahl an
   Einheiten benötigt, um dieses einzunehmen.
   • Wenn in einem Gebiet mehrere Spielende Einheiten stationiert haben, dann gehört das Gebiet
   derjenigen Person die die meisten Einheiten besitzt (wenn dies auch die Mindestanzahl an
   Einheiten erfüllt). Sobald sich die Verhältnis der Einheiten ändern, wird die Herrschaft ggfs.
   neu bestimmt.
   • Sollten beispielweise in einem Gebiet, das A gehört ausschließlich Einheiten eines anderen
   Spielenden B stehen, so geht das Gebiet an B über. Hierbei muss die in der Partie-Konfiguration
   festgelegte Mindestanzahl von Einheiten, um das Gebiet zu erobern, wieder beachtet werden.
   Gebiete können nicht neutral werden. Das heißt immer der Spielende, der zuletzt das Gebiet erobert
   hatte behält das Gebiet. Das gilt auch für Gebiete in denen der Spielende keine Einheiten mehr
   besitzt oder für Gebiete in denen zwei Spielende gleich viele Einheiten haben.
   Für jedes Gebiet wird festgelegt welches Einkommen der Spielende, der das Gebiet besitzt, pro Runde
   bezieht. Wenn ein Gebiet beherrscht wird, soll angezeigt werden welchem Spielenden / Charakter
   dieses Gebiet gehört.
   Am Ende der Abschlussphase einer Runde wird ausgewertet, ob jemand eine Siegbedingung erfüllt.
   In diesem Fall endet die Partie. Andernfalls beginnt die nächste Runde.