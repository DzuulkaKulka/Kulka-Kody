# KulkaKody

[Polski](#polski) | [English](#english)

## Polski

KulkaKody to plugin na serwery Minecraft, który pozwala tworzyć kody z nagrodami i zarządzać nimi bezpośrednio z poziomu gry. Świetnie sprawdzi się podczas eventów, giveawayów czy nagradzania aktywnych graczy.

Wystarczy stworzyć kod, przypisać do niego komendy i udostępnić go graczom. Wszystko możesz skonfigurować za pomocą prostego i przejrzystego GUI.

### Funkcje

* Tworzenie i edytowanie kodów bezpośrednio w grze
* Dowolna liczba komend przypisanych do kodu
* Limity użyć na gracza, na adres IP i dla całego serwera
* Wymagany czas gry do odebrania nagrody
* Możliwość ponownego odebrania kodu po określonym czasie
* Szczegółowe statystyki i historia użyć
* Kopiowanie, wyłączanie i resetowanie kodów
* Konfigurowalne GUI oraz wiadomości
* Obsługa MiniMessage i PlaceholderAPI
* Zapisywanie historii użyć w SQLite

### Komendy

| Komenda | Opis | Uprawnienie |
|---|---|---|
| `/kod <kod>` | Odbieranie nagrody | `kulkakody.use` |
| `/akod` | Panel administratora | `kulkakody.admin` |

### Wymagania

* Paper 1.21.11 lub nowszy
* PlaceholderAPI z rozszerzeniem Statistic (opcjonalnie)

### Instalacja i pierwszy kod

Skopiuj plik JAR do folderu `plugins/` i uruchom ponownie serwer. Użyj Javy 21 dla Paper 1.21.11 lub Javy 25 dla Paper 26.1 i 26.2.

Wpisz `/akod`, utwórz kod `START` i dodaj komendę `give %player% diamond 1` bez ukośnika. Gracz, który wpisze `/kod START`, otrzyma diament.

### Czas gry i ponowny odbiór

* **Zegar** ustawia minimalny czas gry dla wybranego kodu. Kliknij go lewym przyciskiem i wpisz np. `10m 10s`. Plugin odczytuje `%statistic_time_played%` lub korzysta ze statystyk Paper.
* **Perła Endu** ustawia odstęp między odbiorami. Wpisz `12h`, aby każdy gracz mógł ponownie odebrać kod 12 godzin po swoim ostatnim odbiorze. Czas płynie również offline.
* Kliknij wybraną ikonę prawym przyciskiem lub wpisz `0`, aby wyłączyć daną opcję.

Przy włączonym odnawianiu gracz może odebrać kod raz na ustalony okres. Limit IP obowiązuje w tym samym przedziale czasu. Limit globalny nadal obejmuje wszystkie odbiory.

### Powiadomienia o aktualizacjach

Plugin sprawdza publiczny plik [version.txt](version.txt) na GitHubie przy starcie i co 6 godzin. O nowej wersji dowiedzą się na czacie gracze z uprawnieniem `kulkakody.admin`, także gdy dołączą później. Aby wyłączyć sprawdzanie, ustaw `check-for-updates: false` w `config.yml`. Aktualizacje instalujesz ręcznie.

### Jak zbudować plugin

Zainstaluj JDK 25 i otwórz terminal w głównym folderze projektu. Repozytorium zawiera Gradle Wrapper.

| System | Kompilacja | Serwer testowy Paper 26.2 |
|---|---|---|
| Windows (PowerShell) | `.\gradlew.bat build` | `.\gradlew.bat runServer` |
| Linux / macOS | `sh gradlew build` | `sh gradlew runServer` |

Gotowy plik znajdziesz w `build/libs/Kulka-Kody-<wersja>.jar`.

---

## English

KulkaKody is a Minecraft plugin that lets you create and manage reward codes directly in-game. It's great for server events, giveaways, or simply rewarding your active players.

Just create a code, add the commands you want it to run, and share it with your players. You can manage everything through a simple and easy-to-use GUI.

### Features

* Create and edit codes directly in-game
* Add multiple commands to each code
* Set per-player, per-IP and global usage limits
* Require a certain amount of playtime to redeem a code
* Allow players to redeem codes again after a cooldown
* View detailed statistics and redemption history
* Duplicate, disable and reset codes
* Customizable GUI and messages
* MiniMessage and PlaceholderAPI support
* SQLite storage for redemption history

### Commands

| Command | Description | Permission |
|---|---|---|
| `/kod <code>` | Redeem a reward code | `kulkakody.use` |
| `/akod` | Open the admin panel | `kulkakody.admin` |

### Requirements

* Paper 1.21.11 or newer
* PlaceholderAPI with the Statistic expansion (optional)

### Installation and your first code

Copy the JAR into your server's `plugins/` folder and restart the server. Use Java 21 for Paper 1.21.11 or Java 25 for Paper 26.1 and 26.2.

Run `/akod`, create a code called `START` and add `give %player% diamond 1` without a leading slash. Players can then type `/kod START` to receive a diamond.

### Playtime and repeat claims

* **Clock** sets the minimum playtime for the selected code. Left-click it and enter a duration such as `10m 10s`. The plugin reads `%statistic_time_played%` when available and falls back to Paper's own statistics.
* **Ender pearl** sets the cooldown. Enter `12h` to let each player redeem the code again 12 hours after their last claim. Time offline counts too.
* Right-click either icon or enter `0` to turn that option off.

With a cooldown enabled, each player can claim the code once per interval. The IP limit applies over the same rolling interval. The global limit still counts all claims.

### Update notifications

The plugin checks the public [version.txt](version.txt) on GitHub at startup and every six hours. Players with `kulkakody.admin` receive a chat message when a new version is detected or when they join later. Set `check-for-updates: false` in `config.yml` to disable checks. Updates are installed manually.

### Building from source

Install JDK 25 and open a terminal in the project root. The repository includes the Gradle Wrapper.

| System | Build | Paper 26.2 test server |
|---|---|---|
| Windows (PowerShell) | `.\gradlew.bat build` | `.\gradlew.bat runServer` |
| Linux / macOS | `sh gradlew build` | `sh gradlew runServer` |

The compiled plugin targets Java 21 and uses the Paper 1.21.11 API. Find the JAR in `build/libs/Kulka-Kody-<version>.jar`.

## Autor / Author

[Kulka](https://noiz.bio/kulka)
