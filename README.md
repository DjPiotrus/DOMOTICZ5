# Domoticz Wall Dashboard

Aplikacja na tablet ścienny (Android, Kotlin + Jetpack Compose) w orientacji poziomej do sterowania systemem Domoticz.

## Funkcje
- **Clean Architecture + MVVM**
- **Konfiguracja połączenia w UI** (IP, Port, Basic Auth zapisywane w DataStore)
- **Tryb pełnoekranowy (Immersive Mode)** i blokada wygaszania ekranu (`FLAG_KEEP_SCREEN_ON`)
- **Obsługa przełączników, ściemniaczy (Dimmer) oraz rolet** z płynnym suwakiem
- **Poprawiona obsługa wilgotności (Humidity)** (odczyt z pola `Humidity` lub parsowanie z `Data`)
- **Wykresy historii (24h)** z osobnymi wykresami dla temperatury i wilgotności

## Jak zbudować APK na GitHubie?
1. Rozpakuj to archiwum i wgraj wszystkie pliki (wraz z ukrytym folderem `.github`) do swojego repozytorium na GitHubie (gałąź `main`).
2. Przejdź do zakładki **Actions** w repozytorium.
3. Po zakończeniu zadania **Build Android APK** pobierz plik z sekcji **Artifacts** (`DomoticzWall-debug-apk`).
