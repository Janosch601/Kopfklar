# Kopfklar – Android-Projekt

Kopfklar ist ein erster Projektstand eines lokalen ADHS-Alltagsplaners für Erwachsene.

## APK ohne Android Studio erstellen (GitHub)

Die APK wird kostenlos in GitHub Actions gebaut. Android Studio ist dafür nicht nötig.

### 1. Kostenloses GitHub-Konto anlegen
Öffne https://github.com und erstelle ein kostenloses Konto. Bestätige gegebenenfalls deine E-Mail-Adresse.

### 2. Neues Repository erstellen
1. Bei GitHub anmelden.
2. Oben rechts auf **+** und dann **New repository** klicken.
3. Als Namen `Kopfklar` eintragen.
4. **Public** auswählen (für private Repositories können je nach Kontingent Einschränkungen gelten).
5. **Add a README file** nicht auswählen.
6. **Create repository** anklicken.

### 3. Projektdateien hochladen
1. Die ZIP-Datei auf deinem Computer entpacken.
2. Den darin enthaltenen Ordner `Kopfklar` öffnen.
3. Auf der GitHub-Seite des neuen Repositorys **Add file → Upload files** wählen.
4. Alle Dateien und Ordner aus dem entpackten `Kopfklar`-Ordner in den Upload-Bereich ziehen. Wichtig: Nicht den äußeren Ordner als zusätzliche Ebene hochladen; `app`, `build.gradle.kts`, `settings.gradle.kts` und `.github` müssen direkt im Repository liegen.
5. Unten auf **Commit changes** klicken.

**Wichtig zum Ordner `.github`:** Er enthält den Bauauftrag `workflows/build-apk.yml`. Falls dein Computer versteckte Dateien/Ordner beim Ziehen nicht anzeigt, lade den Bauauftrag im nächsten Schritt manuell hoch:
- Im Repository **Add file → Create new file** wählen.
- Als Dateiname exakt `.github/workflows/build-apk.yml` eingeben.
- Den Inhalt aus der gleichnamigen Datei im ZIP hineinkopieren.
- **Commit changes** anklicken.

### 4. APK herunterladen
1. Im Repository oben **Actions** öffnen.
2. Den Lauf **Android APK bauen** anklicken.
3. Warten, bis der Lauf mit einem grünen Häkchen abgeschlossen ist.
4. Unten bei **Artifacts** auf **Kopfklar-APK** klicken.
5. Die heruntergeladene ZIP-Datei entpacken. Darin liegt `app-debug.apk`.

### 5. Auf dem Android-Handy installieren
Die APK auf das Handy übertragen und öffnen. Android kann nachfragen, ob die Installation aus dieser Quelle erlaubt werden soll. Erlaube das nur für den Browser bzw. Dateimanager, mit dem du die APK bewusst geöffnet hast.

## Was in diesem Projektstand enthalten ist
- Native Android-App in Kotlin
- Aufgaben lokal auf dem Gerät speichern
- Tägliche oder ausgewählte Wochentage
- Mehrere Erinnerungszeiten pro Aufgabe
- Android-Benachrichtigungen mit „In 10 Min.“-Schlummeraktion
- Android-Startbildschirm-Widget mit den nächsten offenen Aufgaben
- Erinnerungsscheduling nach einem Neustart des Geräts

## Hinweise
- Das Widget zeigt bis zu fünf offene Aufgaben und öffnet beim Antippen die App; Aufgaben lassen sich im Widget in diesem Projektstand noch nicht direkt abhaken.
- Die Schlummeraktion der Benachrichtigung verschiebt die Erinnerung um 10 Minuten.
- Für exakte Erinnerungen muss Android ggf. unter App-Info → Wecker/Alarme die Berechtigung „Alarme und Erinnerungen“ erlauben.
- Android 13+ fragt nach Benachrichtigungsberechtigung.
- Aufgaben werden lokal in den App-Daten gespeichert. Beim Deinstallieren gehen diese Daten verloren.
- Dies ist ein erster Projektstand, keine fertige oder auf allen Geräten getestete App. Der erfolgreiche Cloud-Build bestätigt zunächst nur, dass eine APK erstellt werden konnte.
