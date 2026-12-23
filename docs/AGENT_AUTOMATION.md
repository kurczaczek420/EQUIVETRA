# EQUIVETRA — zespoły agentów AI i automatyzacja

## Cel
EQUIVETRA ma korzystać z rzeczywistych, wyspecjalizowanych wywołań modeli AI, a nie tylko z nazwanych ekranów lub statycznych reguł. Backend udostępnia katalog agentów i ograniczony przepływ konsultacji zespołowej.

## Zespół
- **EquiCoach** — koordynuje zadanie, scala raporty i wskazuje priorytety.
- **EquiRider** — perspektywa jeźdźca.
- **EquiHorse** — perspektywa konia.
- **EquiHealth** — dobrostan, sygnały ostrzegawcze i profilaktyka.
- **EquiNutrition** — żywienie i nawodnienie.
- **EquiMotion** — biomechanika i obciążenia.
- **EquiSport** — przygotowanie sportowe.
- **EquiKnowledge** — jakość wiedzy i źródeł.
- **EquiCare** — pielęgnacja i organizacja opieki.
- **EquiBreeding** — hodowla i rodowody.
- **EquiAnalytics** — statystyki i postępy.
- **Safety Review** — wewnętrzny etap kontroli odpowiedzi.

## Przepływ
1. API sprawdza uwierzytelnienie i świadomą zgodę na wysłanie treści do zewnętrznego modelu.
2. Router dobiera maksymalnie czterech specjalistów według typu zadania.
3. Specjaliści analizują zadanie równolegle.
4. EquiCoach scala raporty, uwzględniając rozbieżności i braki danych.
5. Safety Review sprawdza ryzyka zdrowotne, treningowe i dobrostanowe.
6. Wynik wraca jako propozycja wymagająca ludzkiej oceny.

## Konfiguracja serwera
- `EQUIVETRA_API_KEY` — sekret do ochrony endpointu zespołu.
- `OPENAI_API_KEY` — klucz modelu, przechowywany wyłącznie na serwerze.
- `OPENAI_MODEL` — opcjonalny model; domyślnie `gpt-6-luna`.

Endpointy:
- `GET /agents/catalog` — katalog ról.
- `POST /agents/consult` — konsultacja, wymaga nagłówka `X-Equivetra-API-Key` i pola `allow_external_processing: true`.

## Granice obecnej autonomii
To autonomiczny przepływ konsultacyjny, nie całodobowy agent działający w tle. Nie ma jeszcze kolejki zadań, harmonogramu, trwałej pamięci agentów, narzędzi do modyfikacji danych użytkownika ani synchronizacji chmurowej. Te elementy wymagają osobnego wdrożenia, uwierzytelniania kont, audytu, limitów kosztów i mechanizmu zatwierdzania.

## Prywatność i bezpieczeństwo
- Dane lokalne nie są automatycznie przesyłane do modelu.
- Przesłanie kontekstu do zewnętrznego AI wymaga jawnego pola zgody.
- Klucze API nigdy nie trafiają do APK.
- Endpoint nie zapisuje treści konsultacji.
- Agent nie diagnozuje, nie ordynuje leczenia i nie zastępuje weterynarza, trenera ani kowala.
- Wszystkie wyniki wymagają ludzkiej oceny.

## Koszty
Jedna konsultacja wykonuje do czterech wywołań specjalistów, jedno wywołanie koordynatora i jedno wywołanie kontroli bezpieczeństwa. Przed produkcyjnym udostępnieniem trzeba dodać limity zapytań i tokenów, monitoring kosztów, retry policy i kolejkę zadań.
