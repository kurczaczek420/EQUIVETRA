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


## Android compatibility and update policy

- Minimum supported Android version: Android 6.0 (API 23).
- Compile / target SDK: API 35.
- Java 17 bytecode; Java time APIs are enabled on older Android versions through core library desugaring.
- The current Android app is Kotlin/Compose and does not declare ABI-specific native libraries; CI produces a universal debug APK.
- Cleartext HTTP is disabled in the application manifest. Network integrations must use HTTPS.
- CI runs Android Lint, unit-test tasks, and a debug APK build; the APK artifact includes its commit and SHA-256 metadata.

### Important: installation updates require a stable signing key

GitHub Actions debug builds use a runner-generated debug signing key. A new runner may generate a different key, so Android can reject installing a later APK over an earlier installation. Do not uninstall the existing app merely to apply an update if its local database contains user data. A stable release signing keystore, stored only in protected GitHub Actions secrets, must be configured before signed in-place updates and an in-app update channel can be enabled. Never commit a keystore or signing passwords to this repository.
