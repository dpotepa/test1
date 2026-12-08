# Gadu (Android)

Gadu: szkielet aplikacji, która zbiera czaty z Messengera, Instagrama, WhatsAppa, Telegrama i Signala
w jedną listę tekstową. Rolki, posty i relacje są zamieniane na krótkie notki.

## Jak to działa

Aplikacja nie korzysta z API komunikatorów. Czyta ich powiadomienia (`NotificationListenerService`)
i odpowiada przez akcję "Odpowiedz" z powiadomienia. Dzięki temu nie łamie regulaminów tych aplikacji.

## Struktura

- `core/` - czysty Kotlin, bez Androida: model wiadomości, filtr treści, skrzynka. Tu są testy.
  - `ContentFilter.kt` - ukrywanie rolek, postów, relacji i (opcjonalnie) zdjęć.
  - `Inbox.kt` - grupowanie w rozmowy, licznik nieprzeczytanych, pomijanie duplikatów.
  - `Source.kt` - obsługiwane aplikacje (po nazwie pakietu).
  - `DismissPolicy.kt` - które powiadomienia wolno usunąć z paska (nigdy połączenia ani stałe).
- `app/` - Android: usługa czytająca powiadomienia, stan aplikacji, ekrany w Compose.

## Testy

```
./gradlew :core:test
```

Raport: `core/build/reports/tests/test/index.html`.

## Budowanie aplikacji

Potrzebny Android SDK (Android Studio albo `ANDROID_HOME`). Moduł `app` dołącza się
tylko, gdy SDK jest dostępne.

```
./gradlew :app:assembleDebug
```

Po instalacji: otwórz Gadu, kliknij "Włącz dostęp do powiadomień" i zaznacz aplikację.

Opcja "Usuwaj wiadomości z paska powiadomień" (domyślnie wyłączona) usuwa odczytane
powiadomienia komunikatorów z paska. Powiadomienia muszą być w systemie włączone,
mogą być ustawione jako ciche.

## Znane ograniczenia

- Widać tylko wiadomości, które przyszły jako powiadomienie po instalacji. Brak starszej historii.
- Lista jest w pamięci, po zamknięciu procesu znika (kolejny krok: Room).
- Teksty powiadomień (np. "sent a reel", "Replied to your story") różnią się między aplikacjami,
  wersjami i językami. Wzorce w `ContentFilter` trzeba sprawdzić na prawdziwych powiadomieniach.
- Grupy w Messengerze mogą mieć inny format tytułu niż zakładany.
- Po odpowiedzi komunikator może ponownie wysłać powiadomienie z naszą wiadomością,
  co da powtórzony wpis.
- Po usunięciu powiadomienia z paska odpowiadanie z Gadu może nie działać w niektórych komunikatorach.
- Powiadomienia zbiorcze (np. "3 nowe wiadomości") zostają w pasku.
- Działa tylko na Androidzie. iOS nie pozwala czytać powiadomień innych aplikacji.
