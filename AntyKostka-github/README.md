# AntyKostka

antykostka

Autor: ykkxz

## Jak używać

1. Ułóż pasek szybkiego wyboru tak, jak chcesz go mieć.
2. Wciśnij **K** i w oknie kliknij **Zapisz obecny pasek**.
3. Gdy kostka pomiesza ci pasek, wciśnij **R**. Przedmioty wracają na swoje miejsca.

AntyKostka działa tylko na pasku (9 slotów). Plecaka, zbroi i drugiej ręki nie rusza.

Klawisze zmienisz w: Opcje, Sterowanie, Przypisanie klawiszy, sekcja AntyKostka.

## Ustawienia w oknie (K)

- **Opóźnienie:** przerwa między ruchami (brak, 50, 100, 150, 200, 300, 500 ms). Przydaje się, gdy anticheat na serwerze nie lubi szybkiego przekładania.
- **Komunikat na czacie:** informacja po ułożeniu paska.

Zapis trafia do pliku `config/antykostka.json` i zostaje po restarcie gry. Wszystkie napisy moda są po polsku.

## Instalacja

Potrzebny jest Fabric Loader. Wrzuć jeden plik `antykostka-1.0.0.jar` do folderu `mods`. Ten sam plik działa na wszystkich obsługiwanych wersjach, mod sam wybiera część pasującą do twojej gry. Fabric API nie trzeba instalować osobno.

Obsługiwane wersje Minecrafta:

- 1.14 do 1.14.4
- 1.15 do 1.15.2
- 1.16.2 do 1.16.5
- 1.17.1
- 1.18.2
- 1.19.2, 1.19.3, 1.19.4
- 1.20 do 1.20.6
- 1.21 do 1.21.11
- 26.1 do 26.4.1

## Budowanie ze źródeł

Potrzebna jest Java 25 (JDK).

```
./gradlew build combinedJar
```

Gotowy plik `antykostka-1.0.0.jar` trafia do folderu `wydanie`.
