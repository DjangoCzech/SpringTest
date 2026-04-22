# Spring Boot Testing Demo

Jednoducha ukazkova aplikace pro vyuku testovani ve Spring Boot.

## Co aplikace obsahuje

- REST API pro `Todo` polozky (`/api/todos`)
- Perzistenci do H2 databaze (JPA)
- Globalni obsluhu chyb a validaci vstupu
- Automaticke nacteni ukazkovych dat pri startu aplikace
- Jednoduchou webovou stranku pro zobrazeni dat a volani API

## Endpointy

- `POST /api/todos` - vytvori novou polozku
- `GET /api/todos` - vrati vsechny polozky
- `GET /api/todos/{id}` - vrati jednu polozku
- `PUT /api/todos/{id}/done` - oznaci polozku jako hotovou
- `DELETE /api/todos/{id}` - smaze polozku

## Predvyplnena data po startu

Pri startu aplikace se automaticky vlozi ukazkove polozky do databaze, pokud je databaze prazdna.

- Implementace: `src/main/java/cz/example/springtestingdemo/todo/TodoDataInitializer.java`
- Seed lze vypnout nastavenim: `app.seed.enabled=false`

V testech je seed vypnuty v `src/test/resources/application-test.properties`, aby byly testy stabilni.

## Webova stranka pro praci s API

Po spusteni aplikace otevrete:

- `http://localhost:8080/`

Stranka umi:

- zobrazit vsechny ukoly (`GET /api/todos`),
- vytvorit novy ukol (`POST /api/todos`),
- oznacit ukol jako hotovy (`PUT /api/todos/{id}/done`),
- smazat ukol (`DELETE /api/todos/{id}`),
- zobrazit JSON odpoved API v panelu na strance.

Implementace stranky je v `src/main/resources/static/index.html`.

## Typy testu v projektu

### 1) Unit test (rychly, bez Spring kontextu)

Soubor:

- `src/test/java/cz/example/springtestingdemo/todo/TodoServiceTest.java`

Co ukazuje:

- Mockovani `TodoRepository` pres Mockito
- Test business logiky ve `TodoService`
- Overeni vyjimek (nenalezeny zaznam)

### 2) Integracni testy

Soubory:

- `src/test/java/cz/example/springtestingdemo/todo/TodoRepositoryIntegrationTest.java` (`@DataJpaTest`)
- `src/test/java/cz/example/springtestingdemo/todo/TodoServiceIntegrationTest.java` (`@SpringBootTest`)

Co ukazuji:

- Napojeni na realnou (test) databazi H2
- Otestovani JPA repository dotazu
- Otestovani service vrstvy s realnymi beany

### 3) Web/API testy controlleru

Soubory:

- `src/test/java/cz/example/springtestingdemo/todo/TodoControllerWebMvcTest.java` (`@WebMvcTest`)
- `src/test/java/cz/example/springtestingdemo/todo/TodoApiIntegrationTest.java` (`@SpringBootTest` + `TestRestTemplate`)

Co ukazuji:

- Test HTTP vrstvy s `MockMvc` (slice test)
- Overeni validace a HTTP status kodu
- End-to-end test API pres skutecne HTTP volani na nahodnem portu

## Spusteni

1. Nainstalujte JDK 21.
2. Nainstalujte Maven nebo pouzijte Maven Wrapper (`mvnw`), pokud jej doplnite.
3. V root projektu spustte:

```bash
mvn test
```

## Spusteni v IntelliJ IDEA

1. Otevrete IntelliJ IDEA a zvolte `File -> Open`.
2. Vyberte korenovou slozku projektu (tam, kde je `pom.xml`).
3. Pockejte na import Maven projektu.

### Nastaveni JDK a Maven v IDEA

1. Otevrete `File -> Project Structure -> Project` a nastavte `Project SDK` na Java 21.
2. Otevrete `File -> Settings -> Build, Execution, Deployment -> Build Tools -> Maven`.
3. U `Maven home path` muzete pouzit `Bundled`, aby nebyl nutny systemovy prikaz `mvn`.

### Spusteni aplikace v IDEA

1. Otevrete soubor `src/main/java/cz/example/springtestingdemo/SpringTestingDemoApplication.java`.
2. Kliknete na zelenou sipku u metody `main` a zvolte `Run`.
3. Aplikace pobezi na adrese `http://localhost:8080`.
4. H2 konzole je dostupna na `http://localhost:8080/h2-console`.

#### Kdyz se aplikace v IDEA hned ukonci

Zkontrolujte prosim tyto body v `Run/Debug Configurations`:

1. Main class je `cz.example.springtestingdemo.SpringTestingDemoApplication`.
2. Run type je `Spring Boot`, ne `JUnit`.
3. Jako modul je vybran modul projektu s `pom.xml`.
4. Neni aktivni test profil (`test`) ani zadne omezujici VM options.

Doporuceny reset konfigurace:

1. Smazte starou run konfiguraci.
2. Spustte znovu main tridu primo ze souboru `SpringTestingDemoApplication`.

V projektu je navic explicitne nastavene:

- `spring.main.web-application-type=servlet`
- `server.port=8080`

To pomaha zabranit tomu, aby se aplikace omylem spustila jako non-web proces a hned skoncila.

Rychla kontrola podle logu:

- Pokud vidite radek jako `Starting TodoServiceIntegrationTest`, spousti se test, nikoli aplikace.
- Pro beznou praci s webem spoustejte pouze `SpringTestingDemoApplication` (Spring Boot run konfigurace).
- Testy spoustejte oddelene a manualne.

#### Jak zabranit automatickemu spousteni testu pri startu aplikace

Ano, je to mozne. Doporuceny postup v IntelliJ IDEA:

1. Otevrete `Run -> Edit Configurations`.
2. Vytvorte nebo upravte konfiguraci typu `Spring Boot` pro main tridu `cz.example.springtestingdemo.SpringTestingDemoApplication`.
3. V casti `Before launch` ponechte pouze `Build` (nebo i to lze odstranit) a odeberte vsechny kroky, ktere spousteji testy nebo Maven goal `test`.
4. Ujistete se, ze nespoustite konfiguraci typu `JUnit`.

Diky tomu se pri startu aplikace spusti pouze aplikace a testy pobezi jen kdyz je spustite samostatne.

#### Manualni spousteni testu az pozdeji

Testy muzete spoustet oddelene, kdykoli budete chtit:

1. Pres gutter ikonu u konkretni testovaci metody nebo tridy.
2. Pres pravy klik na slozku `src/test/java` a volbu `Run All Tests`.
3. Pres Maven panel: `Lifecycle -> test`.

Pokud pouzivate terminal, testy spustite prikazem `mvn test`.

### Spusteni testu v IDEA

1. Vsechny testy: kliknete pravym tlacitkem na slozku `src/test/java` a zvolte `Run All Tests`.
2. Jedna testovaci trida: otevrete tridu a spustte ji zelenou sipkou u nazvu tridy.
3. Jedna testovaci metoda: kliknete na zelenou sipku u konkretni metody.
4. Pres Maven panel: v panelu Maven spustte `Lifecycle -> test`.

### Rychla orientace podle typu testu

1. Unit testy: `src/test/java/cz/example/springtestingdemo/todo/TodoServiceTest.java`
2. Integracni test repository: `src/test/java/cz/example/springtestingdemo/todo/TodoRepositoryIntegrationTest.java`
3. Integracni test service: `src/test/java/cz/example/springtestingdemo/todo/TodoServiceIntegrationTest.java`
4. Web/API slice test (MockMvc): `src/test/java/cz/example/springtestingdemo/todo/TodoControllerWebMvcTest.java`
5. Full API integracni test: `src/test/java/cz/example/springtestingdemo/todo/TodoApiIntegrationTest.java`

## Podrobny popis jednotlivych testu

### 1) TodoServiceTest (unit test)

Soubor: `src/test/java/cz/example/springtestingdemo/todo/TodoServiceTest.java`

Pouzite anotace:

- `@ExtendWith(MockitoExtension.class)`: zapne Mockito integraci pro JUnit 5.
- `@Mock`: vytvori mock objekt zavislosti. Zde mockujete `TodoRepository`, tedy databazova vrstva se nevola realne.
- `@InjectMocks`: vytvori testovanou instanci (`TodoService`) a automaticky do ni vlozi mocky oznacene `@Mock`.
- `@Test`: oznacuje testovaci metodu JUnit 5.

Co delaji konkretni testy a proc se tak jmenuji:

- `create_ShouldPersistNewTodoWithDoneFalse`
	- Nazev je ve stylu `metoda_Should_ocekavaneChovani`.
	- `create` = testujete metodu service vrstvy.
	- `ShouldPersistNewTodoWithDoneFalse` = overujete, ze se vytvori nova polozka a je nastavena jako nedokoncena (`done = false`).
- `getById_ShouldThrowWhenTodoDoesNotExist`
	- `getById` = testujete nacteni podle ID.
	- `ShouldThrowWhenTodoDoesNotExist` = overujete, ze se vyhodi vyjimka, kdyz zaznam neexistuje.
- `markDone_ShouldUpdateTodoState`
	- `markDone` = testujete zmenu stavu na hotovo.
	- `ShouldUpdateTodoState` = overujete, ze po volani je stav opravdu zmeneny.

### 2) TodoRepositoryIntegrationTest (JPA integracni test)

Soubor: `src/test/java/cz/example/springtestingdemo/todo/TodoRepositoryIntegrationTest.java`

Pouzite anotace:

- `@DataJpaTest`: spusti pouze JPA vrstvu (repository, entity, datasource) a obvykle pouzije embedded databazi.
- `@Autowired`: necha Spring vlozit realnou instanci `TodoRepository`.
- `@Test`: oznacuje testovaci metodu.

Metoda testu:

- `findByDone_ShouldReturnOnlyMatchingRows`
	- `findByDone` = testujete custom query metodu repository.
	- `ShouldReturnOnlyMatchingRows` = overujete, ze se vrati jen radky odpovidajici filtru (`done = true`).

### 3) TodoServiceIntegrationTest (service + databaze)

Soubor: `src/test/java/cz/example/springtestingdemo/todo/TodoServiceIntegrationTest.java`

Pouzite anotace:

- `@SpringBootTest`: spusti cely Spring kontext (beany, konfigurace, datasource, service, repository).
- `@Transactional`: kazdy test bezi v transakci, ktera se po testu vrati zpet (izolace testu).
- `@Autowired`: vklada realne beany `TodoService` a `TodoRepository`.
- `@Test`: oznacuje testovaci metodu.

Metoda testu:

- `createAndMarkDone_ShouldWorkThroughServiceAndDatabase`
	- `createAndMarkDone` = test kombinuje dve operace service vrstvy.
	- `ShouldWorkThroughServiceAndDatabase` = overuje, ze tok od service po databazi funguje konzistentne.

### 4) TodoControllerWebMvcTest (web slice test)

Soubor: `src/test/java/cz/example/springtestingdemo/todo/TodoControllerWebMvcTest.java`

Pouzite anotace:

- `@WebMvcTest(TodoController.class)`: spusti pouze MVC vrstvu pro dany controller.
- `@Autowired` u `MockMvc`: vlozi nastroj pro simulaci HTTP volani bez realneho serveru.
- `@MockBean`: vytvori Mockito mock a vlozi jej jako Spring bean do kontextu testu. Zde mockujete `TodoServicePort`.
- `@Test`: oznacuje testovaci metody.

Rozdil `@Mock` vs `@MockBean`:

- `@Mock` je ciste Mockito mock mimo Spring kontext (typicky unit test).
- `@MockBean` je Spring Boot test mock, ktery nahradi bean v ApplicationContext (typicky web/integracni slice test).

Metody testu:

- `create_ShouldReturn201AndBody`
	- `create` = testuje endpoint pro vytvoreni.
	- `ShouldReturn201AndBody` = overuje HTTP 201 a obsah JSON odpovedi.
- `create_ShouldReturn400WhenTitleIsBlank`
	- `create` = porad endpoint pro vytvoreni.
	- `ShouldReturn400WhenTitleIsBlank` = overuje validaci vstupu a spravny status 400.

### 5) TodoApiIntegrationTest (full API integracni test)

Soubor: `src/test/java/cz/example/springtestingdemo/todo/TodoApiIntegrationTest.java`

Pouzite anotace:

- `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)`: spusti celou aplikaci na nahodnem portu.
- `@LocalServerPort`: vlozi cislo portu, na kterem testovana aplikace bezi.
- `@Autowired` u `TestRestTemplate`: vlozi HTTP klienta pro realna API volani v testu.
- `@Test`: oznacuje testovaci metody.

Metody testu:

- `createThenGetById_ShouldReturnPersistedTodo`
	- `createThenGetById` = testuje realny scenar vytvoreni a nasledneho nacteni.
	- `ShouldReturnPersistedTodo` = overuje, ze data zustala ulozena a vratila se korektne.
- `markDoneEndpoint_ShouldChangeState`
	- `markDoneEndpoint` = testuje endpoint pro zmenu stavu.
	- `ShouldChangeState` = overuje, ze po volani endpointu je stav zmenen na `done = true`.

### Doporucena konvence pojmenovani testu

V tomto projektu je pouzita konvence:

- `metodaNeboScenar_Should_ocekavanyVysledek`

Duvod:

- pri cteni testu ihned vidite, co se testuje,
- ihned je jasne, jake chovani povazujete za spravne,
- po padu testu je z nazvu rychle videt, co selhalo.

## Principy tvorby testu

### 1) Pojmenovani testu

Doporucena forma je:

- `metodaNeboScenar_Should_ocekavanyVysledek`

Priklad:

- `create_ShouldReturn201AndBody`

Proc je to uzitecne:

- z nazvu je okamzite videt, co test pokryva,
- testy se lepe cteni i studentum, kteri projekt vidi poprve,
- pri selhani v CI je na prvni pohled jasne, co se rozbilo.

### 2) Arrange - Act - Assert (AAA)

Kazdy test by mel byt strukturovany do tri casti:

1. `Arrange` (priprava): pripravite vstupy, data, mocky a vychozi stav.
2. `Act` (akce): provedete jednu operaci, kterou chcete testovat.
3. `Assert` (overeni): overite vysledek (vracena data, vyjimka, stav, interakce).

Priklad z tohoto projektu:

- `Arrange`: vytvoreni `TodoRequest`, nastaveni `when(...)` u mocku.
- `Act`: volani `todoService.create(request)`.
- `Assert`: overeni `id`, `title`, `done` pomoci AssertJ.

Doporuceni:

- v jednom testu overujte jedno hlavni chovani,
- cast `Act` by mela byt pokud mozno jedna hlavni operace,
- pokud je test dlouhy, oddelte casti komentari `// Arrange`, `// Act`, `// Assert`.

### 3) Kdy pouzit mockovani

Mockovani je vhodne hlavne u unit testu, kdy chcete testovat izolovane jednu tridu bez realne databaze, HTTP vrstvy nebo externich sluzeb.

V tomto projektu:

- `@Mock` + `@InjectMocks` v `TodoServiceTest` (cisty unit test).
- `@MockBean` v `TodoControllerWebMvcTest` (mock se registruje do Spring kontextu web slice testu).

Zakladni pravidla:

1. Mockujte zavislosti, ne testovanou tridu.
2. Mockujte jen to, co je opravdu potreba pro dany test.
3. Overujte chovani (vystup, vyjimku, stav), ne interni implementacni detaily.

### 4) Balanc mezi testy

Prakticky pomer pro vyuku i realny projekt:

1. Vice unit testu (rychle, levne na beh).
2. Mensi pocet integracnich testu (service/repository).
3. Nekolik API testu jako kontrola celeho request-response toku.

Tim ziskate rychlou zpetnou vazbu i jistotu, ze aplikace funguje jako celek.

## Poznamka

V tomto prostredi nebyl dostupny prikaz `mvn`, proto zde neslo testy realne spustit. Podle VS Code diagnostiky ale projekt nehlasi chyby v kodu.
