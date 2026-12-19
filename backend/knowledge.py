"""Curated starter knowledge for EQUIVETRA.

This is educational product content, not a veterinary protocol or a substitute
for an instructor. Entries are deliberately conservative and require expert
review before being presented as professional guidance.
"""
from __future__ import annotations

KNOWLEDGE = [
    {
        "id": "daily-observation",
        "category": "dobrostan",
        "title": "Codzienna obserwacja konia",
        "summary": "Krótka, regularna obserwacja pomaga zauważyć zmiany względem typowego zachowania konia.",
        "checklist": [
            "Zanotuj apetyt i pobieranie wody względem zwykłego poziomu.",
            "Zwróć uwagę na zachowanie, energię i reakcję na otoczenie.",
            "Obserwuj swobodę ruchu i ewentualną kulawiznę.",
            "Sprawdź, czy nie pojawiły się rany, obrzęki lub nietypowe ciepło.",
            "Zapisz kał, oddawanie moczu i istotne odstępstwa od normy."
        ],
        "when_to_escalate": "Nagła apatia, silny ból, objawy kolki, trudności z oddychaniem, poważny uraz lub brak możliwości obciążenia kończyny wymagają pilnego kontaktu z lekarzem weterynarii.",
        "review_required": True
    },
    {
        "id": "training-log",
        "category": "trening",
        "title": "Struktura wpisu treningowego",
        "summary": "Dziennik powinien opisywać obciążenie i reakcję zarówno jeźdźca, jak i konia.",
        "checklist": [
            "Zapisz datę, czas trwania, rodzaj pracy i podłoże.",
            "Opisz rozgrzewkę, główną część i wyciszenie.",
            "Oceń subiektywną intensywność treningu.",
            "Zanotuj zachowanie, jakość ruchu i reakcję konia.",
            "Zapisz odczucia jeźdźca, trudności i jeden cel na kolejny trening."
        ],
        "when_to_escalate": "Ból, wyraźna asymetria, nietypowa niechęć do ruchu lub pogorszenie samopoczucia są sygnałem do przerwania pracy i konsultacji ze specjalistą.",
        "review_required": True
    },
    {
        "id": "hoof-care",
        "category": "pielegnacja",
        "title": "Rutyna kontroli kopyt",
        "summary": "Regularna kontrola kopyt wspiera wczesne zauważanie zmian i planowanie pielęgnacji.",
        "checklist": [
            "Oczyść kopyta przed i po pracy, jeśli to bezpieczne.",
            "Obejrzyj podeszwę, strzałkę i rowki przystrzałkowe.",
            "Zwróć uwagę na zapach, wydzielinę, pęknięcia i ciało obce.",
            "Zapisz datę ostatniej wizyty kowala i zalecany termin kolejnej."
        ],
        "when_to_escalate": "Silny ból, nagła kulawizna, wbite ciało obce lub podejrzenie ropnia wymagają kontaktu z weterynarzem lub kowalem; nie usuwaj głęboko wbitych przedmiotów samodzielnie.",
        "review_required": True
    },
    {
        "id": "feeding-record",
        "category": "zywienie",
        "title": "Dziennik żywienia",
        "summary": "Zapisuj pełną dawkę i zmiany żywieniowe, zamiast oceniać dietę na podstawie pojedynczego składnika.",
        "checklist": [
            "Zapisz rodzaj i ilość paszy objętościowej oraz treściwej.",
            "Uwzględnij masę ciała lub ocenę kondycji, aktywność i stan zdrowia.",
            "Zapisz suplementy, dostęp do wody i soli.",
            "Notuj każdą zmianę dawki i reakcję konia."
        ],
        "when_to_escalate": "Dawkę dopasuj z lekarzem weterynarii lub wykwalifikowanym żywieniowcem, szczególnie przy chorobach metabolicznych, problemach stomatologicznych lub zmianach masy ciała.",
        "review_required": True
    },
    {
        "id": "pair-readiness",
        "category": "para",
        "title": "Gotowość pary koń–jeździec",
        "summary": "Plan pracy powinien uwzględniać możliwości obu stron oraz dobrostan konia.",
        "checklist": [
            "Sprawdź samopoczucie i gotowość jeźdźca.",
            "Oceń zachowanie, ruch i regenerację konia przed treningiem.",
            "Dopasuj zadanie do aktualnego poziomu pary, nie tylko ambicji sportowej.",
            "Zaplanuj przerwy i możliwość zakończenia treningu wcześniej.",
            "Po pracy zapisz reakcję obu stron i wnioski."
        ],
        "when_to_escalate": "Jeżeli występuje ból, lęk, utrata kontroli lub wyraźne przeciążenie, przerwij ćwiczenie i skonsultuj plan z trenerem lub odpowiednim specjalistą.",
        "review_required": True
    }
]

def list_categories():
    return sorted({item["category"] for item in KNOWLEDGE})

def get_topics(category: str | None = None):
    if category is None:
        return KNOWLEDGE
    return [item for item in KNOWLEDGE if item["category"] == category]
