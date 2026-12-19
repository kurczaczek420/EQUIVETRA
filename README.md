# EQUIVETRA — Android MVP

Aplikacja Android w Kotlin + Jetpack Compose. Fundament osobistego narzędzia do zarządzania końmi, treningiem i analizą pary jeździec–koń.

## Aktualne moduły
- Profile koni tworzone przez użytkownika.
- Lokalny profil jeźdźca.
- Dziennik aktywności i obserwacji.
- Ustrukturyzowany rejestr treningów powiązanych z koniem i jeźdźcem.
- Historia zdrowia i opieki: wizyty weterynaryjne, szczepienia, odrobaczanie, kowal, stomatolog, kondycja i pielęgnacja.
- Room database i migracja wcześniejszych danych lokalnych.
- FastAPI backend foundation (niepołączony z aplikacją).

## Budowanie APK bez komputera
1. Otwórz zakładkę Actions w repozytorium.
2. Wybierz EQUIVETRA Android CI.
3. Uruchom workflow lub poczekaj na build po push.
4. Po sukcesie otwórz run i pobierz artefakt `equivetra-debug-apk`.
5. Rozpakuj ZIP artefaktu i zainstaluj APK na Androidzie.

## Wymagania
JDK 17, Gradle 8.9, Android SDK Platform 35.

## Ograniczenia
- Dane są lokalne; nie ma kont, synchronizacji chmurowej ani kopii zapasowej.
- Backend nie jest wdrożony publicznie i nie jest połączony z APK.
- Nie ma podłączonego zewnętrznego modelu AI.
- Nie dodajemy przykładowych profili ani rekordów.
- Historia opieki jest rejestrem wpisów użytkownika, nie narzędziem diagnozy ani leczenia.
- Funkcje zdrowotne nie diagnozują i nie zastępują weterynarza.
- Sukces CI potwierdza kompilację, nie test na fizycznym telefonie.
