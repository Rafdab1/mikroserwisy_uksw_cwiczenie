# Dwa mikroserwisy — wprowadzenie do Event Driven Architecture

Projekt zawiera **dokładnie dwie aplikacje Spring Boot**:

| Aplikacja | Adres | Odpowiedzialność |
| --- | --- | --- |
| `orders-service` | http://localhost:8081 | Zamówienia i ich status |
| `inventory-service` | http://localhost:8082 | Magazyn i rezerwacja towaru |

Każdy mikroserwis działa w osobnej JVM i ma własną bazę H2 w pliku.
Serwisy komunikują się przez Kafkę. **Gotowy przykład działa od początku**;
zadaniem studenta jest dodanie podobnej reakcji na inne zdarzenie.

## Uruchomienie bez Dockera

Wymagania: **JDK 21 i PowerShell**. Pierwszy build potrzebuje dostępu do repozytoriów Gradle.
Nie trzeba instalować Dockera ani Kafki.

W katalogu głównym projektu:

```powershell
.\scripts\start-lab.ps1
```

Skrypt kompiluje projekt i uruchamia oba serwisy w tle. Najpierw startują zamówienia z brokerem,
a potem magazyn. Skrypt czeka na gotowość aplikacji.

```powershell
# Sprawdzenie gotowego przykładu
.\scripts\smoke-test.ps1

# Podgląd logów magazynu; Ctrl+C kończy tylko podgląd
Get-Content .local\logs\inventory-service.log -Tail 40 -Wait

# Zatrzymanie obu serwisów
.\scripts\stop-lab.ps1
```

Logi i dane znajdują się w `.local/`, poza Gitem.
Log danej aplikacji jest zastępowany przy jej ponownym uruchomieniu.

Po zmianie kodu magazynu:

```powershell
.\scripts\stop-lab.ps1 -Service inventory-service
.\scripts\start-lab.ps1 -Service inventory-service
```

Po zmianie kodu zamówień zatrzymaj i uruchom oba serwisy — zmieni się też adres lokalnego brokera:

```powershell
.\scripts\stop-lab.ps1
.\scripts\start-lab.ps1
```

Można również użyć dwóch terminali IntelliJ, zawsze z katalogu głównego:

```powershell
# Terminal 1
.\gradlew.bat :orders-service:bootLocal

# Terminal 2, po uruchomieniu zamówień
.\gradlew.bat :inventory-service:bootLocal
```

Procesy uruchomione w terminalach zatrzymuj przez Ctrl+C.
Nie mieszaj tego sposobu ze skryptami, które zarządzają tylko uruchomionymi przez siebie procesami.

## Gotowy przykład: reakcja na OrderPlaced

```mermaid
sequenceDiagram
    participant U as Klient HTTP
    participant O as orders-service
    participant K as Kafka
    participant I as inventory-service
    U->>O: POST /orders
    O->>O: Zapis zamówienia PENDING
    O->>K: OrderPlaced
    O-->>U: 201 i identyfikator zamówienia
    K->>I: OrderPlaced
    I->>I: Rezerwacja i zapis stanu magazynu
    I->>K: StockReserved albo StockRejected
    K->>O: Wynik rezerwacji
    O->>O: CONFIRMED albo REJECTED
    U->>O: GET /orders/{id}
    O-->>U: Aktualny status
```

Kafka w tym diagramie jest infrastrukturą uruchamianą wewnątrz lokalnego procesu `orders-service`.
Nie jest trzecią aplikacją.

Początkowe produkty: `BOOK-1` — 10 sztuk, `KEYBOARD-1` — 5 sztuk, `STICKER-1` — 0 sztuk.
Dane przykładowe są dodawane tylko wtedy, gdy produktu jeszcze nie ma.
Restart magazynu nie uzupełnia zapasu.

Otwórz [requests/lab.http](requests/lab.http) w IntelliJ i wykonuj żądania po kolei:

1. Ustaw zapas `BOOK-1` na 10 sztuk.
2. Zamów 2 sztuki.
3. Odczytaj zamówienie — po obsłudze zdarzeń ma status `CONFIRMED`.
4. Odczytaj magazyn — zostało 8 sztuk.
5. Zamów produkt bez wystarczającego zapasu — ostateczny status to `REJECTED`.

Odpowiedź na utworzenie zamówienia zawiera `PENDING`.
Wynik rezerwacji przychodzi później przez zdarzenie; sprawdzisz go przez `GET /orders/{id}`.

### Kod do przeczytania jako wzór

1. [OrderEventsListener](inventory-service/src/main/java/org/grek/inventory/infrastructure/messaging/OrderEventsListener.java) — odbiera `OrderPlaced` i wywołuje serwis aplikacyjny.
2. [DefaultInventoryService.reserve](inventory-service/src/main/java/org/grek/inventory/application/DefaultInventoryService.java) — pobiera produkt, rezerwuje towar, zapisuje i zleca publikację wyniku.
3. [StockItem](inventory-service/src/main/java/org/grek/inventory/domain/StockItem.java) — zawiera regułę rezerwacji.
4. [KafkaReservationEventPublisher](inventory-service/src/main/java/org/grek/inventory/infrastructure/messaging/KafkaReservationEventPublisher.java) — wysyła wynik do Kafki.
5. [InventoryEventsListener](orders-service/src/main/java/org/grek/orders/infrastructure/messaging/InventoryEventsListener.java) w zamówieniach — odbiera wynik i wywołuje zmianę statusu.

## Zadanie: oddaj towar po anulowaniu zamówienia

**Na wzór obsługi OrderPlaced dodaj reakcję na OrderCancelled.**

Gotowe są już:

- endpoint `POST /orders/{id}/cancel`, dostępny dla zamówienia `CONFIRMED`;
- zmiana statusu zamówienia na `CANCELLED`;
- publikacja zdarzenia `OrderCancelled` z produktem i liczbą sztuk;
- topic, listener oraz odczyt i walidacja JSON;
- interfejs `InventoryService.returnStock(productId, quantity)`;
- operacja domenowa `StockItem.returnQuantity(quantity)`.

Uzupełnij **dwa miejsca oznaczone ZADANIE**:

1. W [DefaultInventoryService.returnStock](inventory-service/src/main/java/org/grek/inventory/application/DefaultInventoryService.java) pobierz produkt przez repozytorium, wywołaj gotową operację domenową i zapisz produkt. Wzoruj się na `reserve`.
2. W [OrderCancellationListener](inventory-service/src/main/java/org/grek/inventory/infrastructure/messaging/OrderCancellationListener.java) zastąp komunikat ćwiczenia wywołaniem tej operacji, przekazując dane ze zdarzenia. Wzoruj się na `OrderEventsListener`.

Nie trzeba pisać serializacji, zmieniać konfiguracji Kafki ani implementować endpointu anulowania.
Magazyn reaguje na zdarzenie; nie wywołuje przez HTTP serwisu zamówień.

### Sprawdzenie zadania

Uruchom ponownie magazyn po zmianie kodu i wykonaj:

```powershell
.\scripts\check-exercise.ps1
```

| Krok | Status zamówienia | Stan produktu |
| --- | --- | --- |
| Przygotowanie produktu | — | 10 |
| Rezerwacja 2 sztuk | CONFIRMED | 8 |
| Anulowanie i obsługa zdarzenia | CANCELLED | 10 |

**Przed wykonaniem zadania ten test celowo zgłasza brak zwrotu towaru.**
Listener tylko zapisuje anulowanie w logu, a stan pozostaje równy 8.
Po uzupełnieniu reakcji wynik powinien być `PASS`.

Skrypt zawsze tworzy nowy produkt testowy. Przy próbach ręcznych używaj nowego zamówienia:
ponowne anulowanie zamówienia już anulowanego zwraca 409 i nie publikuje następnego zdarzenia.

Po ćwiczeniu student powinien wskazać, kto publikuje zdarzenie, kto je obsługuje
i dlaczego nadawca nie musi znać adresu HTTP odbiorcy.

## Architektura heksagonalna

W obu serwisach obowiązuje ten sam układ:

```text
org.grek.<serwis>/
├── domain/                    modele i reguły biznesowe; zwykła Java
├── application/
│   ├── Default...Service      przebieg operacji aplikacji
│   └── port/
│       ├── in/                interfejsy wywoływane przez REST i listenery
│       └── out/               interfejsy zapisu i publikacji zdarzeń
└── infrastructure/
    ├── web/                   kontrolery i DTO HTTP
    ├── messaging/             listenery, kontrakty JSON i publikacja
    ├── persistence/           encje JPA, repozytoria i adaptery
    └── config/                konfiguracja Springa
```

`in` i `out` opisują kierunek względem aplikacji:

- **Wejście:** `OrderEventsListener → InventoryService → DefaultInventoryService`.
- **Wyjście do bazy:** `DefaultInventoryService → StockRepository → JpaStockRepositoryAdapter → H2`.
- **Wyjście do Kafki:** `DefaultInventoryService → ReservationEventPublisher → KafkaReservationEventPublisher → Kafka`.

`InventoryService` i `OrderService` to interfejsy portów wejściowych.
`DefaultInventoryService` i `DefaultOrderService` są ich implementacjami.

`StockRepository` i `OrderRepository` to porty dostępu do danych.
Nie zależą od H2 ani Spring Data. Adaptery `JpaStockRepositoryAdapter` i `JpaOrderRepositoryAdapter`
korzystają z technicznych repozytoriów `SpringDataStockRepository` i `SpringDataOrderRepository`.

Domena nie zależy od innych warstw. Aplikacja zależy od domeny i własnych portów.
Spring, Kafka, REST oraz JPA znajdują się w infrastrukturze.
Nie ma własnego mechanizmu obsługi transakcji ani blokad bazodanowych.

## API i zdarzenia

| Metoda i adres | Działanie |
| --- | --- |
| `POST :8081/orders` | Utwórz zamówienie: `{"productId":"BOOK-1","quantity":2}` |
| `GET :8081/orders/{id}` | Odczytaj status |
| `POST :8081/orders/{id}/cancel` | Anuluj potwierdzone zamówienie |
| `GET :8082/inventory` | Lista produktów |
| `GET :8082/inventory/{productId}` | Stan produktu |
| `PUT :8082/inventory/{productId}` | Ustaw zapas: `{"availableQuantity":10}` |
| `GET :8081/actuator/health` i `GET :8082/actuator/health` | Stan aplikacji |

| Topic | Nadawca | Odbiorca | Zdarzenia |
| --- | --- | --- | --- |
| `orders.events.v1` | orders-service | inventory-service | OrderPlaced |
| `inventory.events.v1` | inventory-service | orders-service | StockReserved, StockRejected |
| `orders.cancelled.v1` | orders-service | inventory-service | OrderCancelled |

Klucz rekordu to `orderId`. Pola JSON: `eventId`, `eventType`, `schemaVersion`,
`occurredAt`, `orderId`, `productId`, `quantity`.
Wynik rezerwacji zawiera też `reason`, np. `INSUFFICIENT_STOCK`.

Każdy serwis ma własne reprezentacje zdarzeń i własne encje.
Nie ma wspólnej biblioteki modeli bazodanowych.

Klasy DTO zdarzeń mają sufiks `Event`: `OrderPlacedEvent`, `OrderCancelledEvent`,
`StockReservedEvent` i `StockRejectedEvent`. Pole JSON `eventType` określa zdarzenie biznesowe:
`OrderPlaced`, `OrderCancelled`, `StockReserved` albo `StockRejected`.
W kodzie pole to ma typ `EventType`, a listener rozróżnia zdarzenia przez wartości enuma.

## Budowanie i weryfikacja

```powershell
.\gradlew.bat build
```

Build wykonuje testy integracyjne z prawdziwym brokerem embedded i buduje dwa pliki JAR.
Testy sprawdzają REST, walidację, komunikację przez Kafkę, rezerwację,
reakcję na wynik i publikację anulowania.

Build sprawdza granice warstw przez osobną kompilację:
domeny tylko z JDK, a aplikacji tylko z JDK i domeną.
Import Springa, JPA lub adaptera do środka heksagonu zatrzyma budowanie.

`smoke-test.ps1` sprawdza dwa uruchomione procesy.
Opcja `-IncludeRestart` umożliwia prowadzącemu dodatkowe sprawdzenie restartu magazynu.
Test ćwiczenia `check-exercise.ps1` jest osobny i nie blokuje budowania wersji startowej.

## Lokalny broker i dane

[EmbeddedKafkaKraftBroker](https://docs.spring.io/spring-kafka/reference/testing.html)
uruchamia prawdziwą Kafkę w JVM. Launcher jest w testowych źródłach zamówień:
[LocalOrdersApplication](orders-service/src/test/java/org/grek/orders/infrastructure/local/LocalOrdersApplication.java).

Broker używa dynamicznego portu. Launcher zapisuje adres do `.local/kafka.properties`,
a profil `local` obu serwisów odczytuje ten plik.
Nie ustawiaj ręcznie portu 9092 w tym trybie.

Zatrzymanie zamówień zatrzymuje też brokera. Nowy start tworzy nowy dziennik zdarzeń i nowe offsety.
Dane H2 zostają w `.local/data/orders.mv.db` i `.local/data/inventory.mv.db`.
Po restarcie całego środowiska wykonuj demonstrację na nowych zamówieniach.

Profil `local` nasłuchuje tylko na adresie pętli zwrotnej i udostępnia endpoint zamknięcia
używany przez skrypty. Skrypty sprawdzają tożsamość procesu przed jego zatrzymaniem.

To przykład wprowadzający: zapis i publikacja są osobnymi operacjami, a powtórne dostarczenie
zdarzenia nie jest zabezpieczone przed kolejnym zmniejszeniem stanu.
Te zagadnienia nie są częścią zadania. Techniczna obsługa błędnych wiadomości jest przygotowana
w adapterach; takie rekordy trafiają do topiców `.DLT`.

### Podłączenie zewnętrznej Kafki w przyszłości

Zwykłe pliki JAR nie zawierają embedded brokera ani bibliotek testowych.
Profil `external` jest domyślny. Z osobnym brokerem można uruchomić:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS = 'localhost:9092'
# Osobne terminale:
java -jar orders-service\build\libs\orders-service-0.0.1-SNAPSHOT.jar
java -jar inventory-service\build\libs\inventory-service-0.0.1-SNAPSHOT.jar
```

Uruchamiaj z katalogu głównego po zatrzymaniu lokalnego laboratorium.
Oba warianty używają domyślnie tych samych portów HTTP i plików H2.
