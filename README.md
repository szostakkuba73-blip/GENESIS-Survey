# GENESIS Survey 2.0 – eksperymentalny agent

Wersja 2.0 instaluje się obok 1.0 (oddzielny identyfikator aplikacji, osobne dane). Dodaje opcjonalne monitorowanie ofert Mercatai przez publicznie udokumentowane GET /api/v1/tasks, co około 15 minut, zależnie od Androida. Nie potwierdzono dostępności API z telefonu; błędy są wyświetlane, a nie zastępowane fikcyjnymi ofertami. Monitor nie przesyła danych ankiet, nie loguje się, nie składa ofert i nie wypłaca środków. Monitorowanie trzeba ponownie aktywować po restarcie, jeśli Android usunął zadanie. Lokalne narzędzia tekstowe nie są płatnymi zleceniami. Automatyczna realizacja płatnych zleceń wymaga odrębnej integracji, konta operatora i uprawnień finansowych. Dokumentacja: https://www.mercatai.eu/ai-agents

# GENESIS Survey 1.0

Projekt Android (Java, Android 9 lub nowszy). Asystent płatnych ankiet, a nie automat odpowiadający za użytkownika. Nie używa roota, API AI, konta Google, PayPal ani serwera. Nie ma uprawnienia INTERNET. Kod nie odczytuje ekranu ani nie klika w innych aplikacjach.

## Co robi
- Rejestruje nowe i aktywne powiadomienia z AttaPoll (com.requapp.requ) i Prime Opinion (com.primeopinion.appname), jeśli zawierają słowa związane z ankietami. Nie przechowuje ich pełnej treści.
- Rozpoznaje proste kwoty w PLN/zł i minuty. Nie przelicza punktów, innych walut ani nie potwierdza dostępności ankiety. Wyniki są orientacyjne, można dodawać oferty ręcznie.
- Sortuje zapisane oferty według szacowanej stawki godzinowej (60 × kwota / minuty).
- Prowadzi ręczny rejestr faktycznych zarobków i czasu, nie łączy się z saldem platform ani PayPal.
- Odświeża widoczną listę co minutę; systemowy listener odbiera powiadomienia niezależnie od otwartego ekranu aplikacji, o ile Android go utrzymuje i przyznał dostęp.

## Budowa i instalacja
W GitHub Actions wybierz Build GENESIS Survey APK. Po zakończeniu pobierz artefakt GENESIS-Survey-APK, rozpakuj i otwórz app-debug.apk. Na komputerze można zbudować projekt za pomocą Android Studio, JDK 17, Gradle 8.9 i Android SDK 35. Polecenie: gradle :app:assembleDebug.

To testowy APK podpisany kluczem debug. Kolejne buildy na osobnych maszynach mogą mieć inne klucze debug, co może wymagać odinstalowania poprzedniej wersji i utraty lokalnych danych. Nie wyłączaj Play Protect.

## Pierwsze uruchomienie
Zainstaluj AttaPoll i Prime Opinion z Google Play, załóż konta i włącz ich powiadomienia. W GENESIS Survey wybierz „Włącz dostęp do powiadomień”, znajdź GENESIS Survey i świadomie przyznaj dostęp. Dostęp do powiadomień jest szerokim uprawnieniem systemowym. Kod filtruje pakiety przed analizą i przechowuje tylko metadane wybranych powiadomień. Możesz cofnąć dostęp i usunąć dane. Jeśli Android blokuje dostęp ze względów bezpieczeństwa, nie obchodź blokady; używaj ręcznego dodawania ofert.

Odpowiadaj na ankiety samodzielnie. Po otrzymaniu wynagrodzenia dodaj je do rejestru. Dostarczanie powiadomień zależy od systemu, ustawień i samych platform. Brak gwarancji ofert i przychodu, automatycznej wypłaty i automatycznego wypełniania ankiet.

Testy logiki: javac -encoding UTF-8 -d test-out app/src/main/java/pl/genesis/survey/SurveyLogic.java tests/LogicTest.java
Następnie: java -ea -cp test-out LogicTest
