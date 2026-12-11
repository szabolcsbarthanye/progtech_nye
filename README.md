## 1. A projektről

Ez a projekt egy Java 21 nyelven készült, parancssoros, kétszemélyes Rush Hour NxM stratégiai csúszó-blokk táblajáték. A játék célja, hogy a humán játékos a saját céljárművét (`A`), míg a gépi ellenfél (AI) a saját céljárművét (`B`) az akadályozó járművek megfelelő elcsúsztatásával elsőként juttassa el a tábla szélén található kijáratához.

## 2. Főbb funkciók

- Véletlenszerű, átfedésmentes 6×12-es pályagenerálás külső kezdőfájl hiányában.
- Kétszemélyes játékmenet közös NxM-es táblán (humán játékos vs. véletlenszerűen lépő gépi ellenfél).
- Parancsminta (Command pattern) alapú konzolos vezérlés (`commands` csomag):
  - `<vehicle> <up|down|left|right> <steps>` – jármű csúsztatása a rögzített tengelye mentén (pl. `A right 2`).
  - `savetxt [fájlnév]` / `loadtxt [fájlnév]` – aktuális pálya mentése és betöltése szövegfájlból (`.txt`).
  - `savexml [fájlnév]` / `loadxml [fájlnév]` – folyamatban lévő teljes játékállapot mentése és visszatöltése XML-fájlból (`.xml`).
  - `scores` – ranglista (high score táblázat) megjelenítése.
  - `help` – elérhető parancsok listázása.
  - `exit` / `quit` – kilépés a játékból.
- Győzelmek tartós tárolása beágyazott H2 JDBC adatbázisban.
- Részletes naplózás Logback segítségével.

## 3. Felhasznált technológiák

- Java 21
- Apache Maven
- JUnit 5
- Mockito
- H2 Database (JDBC)
- JaCoCo
- Checkstyle (`google_checks.xml`)
- Logback (SLF4J)

## 4. A program futtatásához szükséges környezet

A program fordításához és futtatásához az alábbiak szükségesek:

- Java Development Kit (JDK) 21
- Apache Maven
- A projekt forráskódja vagy az elkészített futtatható JAR-fájl

## 5. A projekt fordítása és tesztelése

A projekt könyvtárában (`RushHOUR`) az alábbi Maven-parancs futtatható:

```bash
mvn clean install
```

A parancs lefuttatja a Checkstyle kódstílus-ellenőrzést, lefordítja a forráskódot, futtatja az egységteszteket, elkészíti a JaCoCo lefedettségi jelentést, valamint legenerálja a függőségeket is tartalmazó futtatható JAR-fájlt.

## 6. A program indítása

A projekt IntelliJ IDEA fejlesztőkörnyezetből a `hu.nye.progtech.rushhour.Main` osztály futtatásával indítható.

Az elkészített futtatható JAR-fájl parancssorból történő indítása:

```bash
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Opcionálisan egy külső szöveges kezdőpálya is megadható parancssori argumentumként:

```bash
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar board.txt
```

## 7. Adatok és mentések

- A szöveges pályamentések (`board.txt`) és a teljes játékállapot XML-mentései (`savegame.xml`) az aktuális futtatási könyvtárban jönnek létre.
- A játékosok győzelmeit a beágyazott H2 adatbázis tárolja (`rushhour-db.mv.db`), a ranglista a győzelmek száma szerint csökkenő sorrendben jelenik meg.
- A futás közbeni részletes naplóbejegyzések a `rush-hour.log` fájlba kerülnek.

## 8. Tesztelés

A projekt JUnit 5 és Mockito alapú automatikus egységteszteket tartalmaz, amelyek a játéklogikát (`service`), a parancskezelést (`commands`), a fájl-, XML- és H2 adatbázis-kezelést (`persistence`), valamint a konzolos felületet (`ui`) ellenőrzik.

Csak a tesztek futtatása:

```bash
mvn test
```

A JaCoCo kódlefedettségi jelentés a következő helyen található:

```text
target/site/jacoco/index.html
```

## 9. Készítette

- **Név:** Bartha Szabolcs
- **Neptun kód:** QVJI09
- **Tantárgy:** Programozási technológiák (ProgTech)
- **Intézmény:** Nyíregyházi Egyetem
- **Készítés éve:** 2026
