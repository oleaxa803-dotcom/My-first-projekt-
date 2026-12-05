# Focus Extensions — prototyp Android

To jest **prototyp źródłowy**, a nie gotowy ani przetestowany APK. Aplikacja używa GeckoView i pokazuje prosty ekran przeglądarki. Zawiera wstępny przepływ instalacji podpisanego dodatku XPI z Mozilla Add-ons przez bezpośredni adres HTTPS oraz prośbę o potwierdzenie uprawnień.

## Ważne ograniczenia wersji alpha

- To osobna aplikacja `pl.example.focusextensions`; nie modyfikuje ani nie zastępuje zainstalowanego Firefox Focus.
- To nie jest pełny fork Focus. Nie przeniesiono jeszcze wszystkich mechanizmów Focus (automatyczne czyszczenie, ochronę przed śledzeniem, ustawienia prywatności i interfejs).
- Instalacja wymaga bezpośredniego URL do podpisanego pliku `.xpi` z `addons.mozilla.org`, a nie samej strony opisu dodatku.
- Nie ma jeszcze pełnego katalogu AMO ani ekranu listy/włączania/wyłączania/usuwania dodatków.
- Kod nie został skompilowany ani przetestowany na urządzeniu w tym środowisku. Przed codziennym użyciem wymaga kompilacji, testów i przeglądu bezpieczeństwa.

## Budowanie APK bez komputera — GitHub Actions

1. Zaloguj się do GitHub i utwórz nowe **publiczne lub prywatne repozytorium** o nazwie `focus-extensions`.
2. Wgraj zawartość tego archiwum do repozytorium, zachowując strukturę katalogów i ukryty katalog `.github`.
3. Otwórz kartę **Actions** i włącz workflows, jeśli GitHub o to poprosi.
4. Uruchom workflow **Build Android APK** przyciskiem **Run workflow** albo poczekaj na zakończenie budowania po dodaniu plików do gałęzi `main`.
5. Po udanym buildzie otwórz wykonany workflow i pobierz artefakt `focus-extensions-debug-apk`.
6. Rozpakuj ZIP z artefaktem na telefonie i zainstaluj APK. Android może poprosić o zgodę na instalowanie aplikacji z używanej przeglądarki lub menedżera plików.

Debug APK jest podpisany kluczem debugowym CI. Nie należy traktować go jako wydania produkcyjnego ani publikować w sklepie.

## Wymagania projektu

- Android API 26+ (Android 8.0+); docelowo test na Samsung Galaxy A34.
- JDK 17, Gradle 8.9, Android SDK Platform 35.
- GeckoView `161.0.20261130185826` z repozytorium Maven Mozilli.

## Źródła techniczne

- GeckoView WebExtensions: https://firefox-source-docs.mozilla.org/mobile/android/geckoview/consumer/web-extensions.html
- WebExtensionController API: https://mozilla.github.io/geckoview/javadoc/mozilla-central/org/mozilla/geckoview/WebExtensionController.html
- Firefox Focus Android source history: https://github.com/mozilla-mobile/focus-android
- Nira Browser (inspiracja dla funkcji dodatków): https://github.com/prirai/nira-browser

## Licencje

Kod tego prototypu jest udostępniony na MPL-2.0. GeckoView i kod Mozilli podlegają własnym licencjom i warunkom. Nie kopiowano tu kodu Nira ani Petal.
