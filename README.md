# EQUIVETRA — Android MVP

Aplikacja Android w Kotlin + Jetpack Compose. Fundament osobistego narzędzia do zarządzania końmi, treningiem i analizą pary jeździec–koń.

## Aktualne moduły
- Profile koni tworzone przez użytkownika.
- Lokalny profil jeźdźca.
- Dziennik aktywności i obserwacji.
- Ustrukturyzowany rejestr treningów.
- Historia zdrowia i opieki.
- Room database i migracje lokalnych danych.
- Fundament backendu FastAPI (niepołączony z aplikacją).

## Budowanie APK bez komputera
1. Otwórz zakładkę Actions w repozytorium.
2. Wybierz EQUIVETRA Android CI.
3. Po sukcesie otwórz run i pobierz artefakt equivetra-debug-apk.
4. Rozpakuj ZIP artefaktu i zainstaluj APK na Androidzie.

## Wymagania
JDK 17, Gradle 8.9, Android SDK Platform 35.

## Ograniczenia
- Dane są lokalne; nie ma kont, synchronizacji chmurowej ani kopii zapasowej.
- Backend nie jest wdrożony publicznie i nie jest połączony z APK.
- Nie ma podłączonego zewnętrznego modelu AI.
- Nie dodajemy przykładowych profili ani rekordów.
- Funkcje zdrowotne nie diagnozują i nie zastępują weterynarza.
- Sukces CI potwierdza kompilację, nie test na fizycznym telefonie.

## Android compatibility
- Minimum Android 6.0 (API 23); compile/target SDK 35.
- Java 17 z core library desugaring.
- Cleartext HTTP wyłączony; integracje sieciowe muszą używać HTTPS.
- CI wykonuje Android Lint, zadanie testów jednostkowych, buduje APK i zapisuje SHA-256.

## Automatyzacja podpisanych wydań
Workflow Signed Android Release uruchamia się po wypchnięciu tagu v* lub ręcznie. Wymaga czterech chronionych sekretów GitHub Actions:
- ANDROID_KEYSTORE_BASE64 — keystore JKS/PKCS12 zakodowany Base64.
- ANDROID_KEYSTORE_PASSWORD
- ANDROID_KEY_ALIAS
- ANDROID_KEY_PASSWORD

Keystore i hasła nie mogą trafić do repozytorium ani APK. Bez wszystkich sekretów workflow celowo zatrzyma się przed kompilacją. Po sukcesie publikuje podpisany APK, sumę SHA-256 i metadane jako GitHub Release. Przed kolejnym wydaniem należy zwiększyć versionCode i zaktualizować versionName w app/build.gradle.kts.

## Ważne: zachowanie danych
Debug buildy Actions mogą być podpisywane innym kluczem na różnych runnerach. Android może wtedy odrzucić instalację aktualizacji. Nie odinstalowuj istniejącej aplikacji, jeśli zawiera dane użytkownika. Pierwszy stabilny klucz wydania może też różnić się od debug key. Przed zmianą tożsamości podpisu należy wdrożyć i zweryfikować eksport/import kopii danych. Automatyczna aktualizacja w aplikacji nie jest jeszcze wdrożona.
