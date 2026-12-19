# EQUIVETRA — Android MVP 0.2.0

Aplikacja Android w Kotlin + Jetpack Compose. Projekt jest fundamentem MVP dla zarządzania końmi, treningiem i analizą pary jeździec–koń.

## Moduły
- Android app (Compose, dark UI).
- Profile koni, profil jeźdźca i dziennik aktywności (lokalna pamięć urządzenia).
- FastAPI backend foundation.
- GitHub Actions: automatyczne budowanie debug APK po push/PR lub ręcznie.

## Budowanie APK bez komputera
1. Otwórz zakładkę Actions w repozytorium.
2. Wybierz EQUIVETRA Android CI.
3. Kliknij Run workflow (albo poczekaj na build po push).
4. Po sukcesie otwórz run i pobierz artefakt equivetra-debug-apk.
5. Rozpakuj ZIP artefaktu i zainstaluj APK na Androidzie.

## Wymagania
JDK 17, Gradle 8.9, Android SDK Platform 35.

## Backend
W folderze backend: pip install -r requirements.txt, następnie uvicorn main:app --reload. Endpointy: /health, /pair-context/preview.

## Ważne ograniczenia
- Dane aplikacji są lokalne; nie ma jeszcze kont, synchronizacji chmurowej ani odzyskiwania konta.
- Backend nie jest wdrożony publicznie i nie jest jeszcze połączony z aplikacją.
- Nie ma podłączonego zewnętrznego modelu AI.
- Funkcje zdrowotne mają charakter informacyjny; aplikacja nie diagnozuje i nie zastępuje weterynarza ani trenera.
- Build musi zostać potwierdzony przez GitHub Actions; samo dodanie workflow nie oznacza, że APK zostało już poprawnie zbudowane.
