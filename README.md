# progtech_nye
1. A projektről

Ez a projekt egy Java 21 nyelven készült, parancssoros, kétszemélyes Rush Hour NxM stratégiai csúszó-blokk táblajáték. 
A játék célja, hogy a humán játékos a saját céljárművét (A), míg a gépi ellenfél (AI) a saját céljárművét (B) az akadályozó járművek megfelelő elcsúsztatásával elsőként juttassa el a tábla szélén található kijáratához.

2. Főbb funkciók
   Véletlenszerű, átfedésmentes 6×12-es pályagenerálás külső kezdőfájl hiányában.
   Kétszemélyes játékmenet közös $N \times M$-es táblán (humán játékos vs. véletlenszerűen lépő gépi ellenfél).
   Parancsminta (Command pattern) alapú konzolos vezérlés (commands csomag):<vehicle> <up|down|left|right> <steps> – jármű csúsztatása a rögzített tengelye mentén (pl. A right 2).
   savetxt [fájlnév] / loadtxt [fájlnév] – aktuális pálya mentése és betöltése szövegfájlból (.txt).
   savexml [fájlnév] / loadxml [fájlnév] – folyamatban lévő teljes játékállapot mentése és visszatöltése XML-fájlból (.xml).scores – ranglista (high score táblázat) megjelenítése.
   help – elérhető parancsok listázása.
   exit / quit – kilépés a játékból.
   Győzelmek tartós tárolása beágyazott H2 JDBC adatbázisban.
   Részletes naplózás Logback segítségével.

3. Felhasznált technológiák

  Java 21
  Maven
  JUnit 5
  Mockito
  H2 Database (JDBC)
  JaCoCo
  Checkstyle (google_checks.xml)
  Logback (SLF4J)

4. A program futtatásához szükséges környezet
  
  A program fordításához és futtatásához az alábbiak szükségesek:
  Java Development Kit (JDK) 21
  Apache Maven
  A projekt forráskódja vagy az elkészített futtatható JAR-fájl

5. A projekt fordítása és tesztelése

   A projekt könyvtárában (RushHOUR) az alábbi Maven-parancs futtatható:

   mvn clean install

   A parancs lefuttatja a Checkstyle kódstílus-ellenőrzést, lefordítja a forráskódot, futtatja az egységteszteket, elkészíti a JaCoCo lefedettségi jelentést, valamint legenerálja a függőségeket is tartalmazó futtatható JAR-fájlt.

6. A program indítása

   A projekt IntelliJ IDEA fejlesztőkörnyezetből a hu.nye.progtech.rushhour.Main osztály futtatásával indítható.
   Az elkészített futtatható JAR-fájl parancssorból történő indítása:

   java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar

   Opcionálisan egy külső szöveges kezdőpálya is megadható parancssori argumentumként:

   java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar board.txt

7. Adatok és mentések

   A program az alábbi fájlokat hozza létre a futtatási könyvtárban:

   Szöveges pályamentés: alapértelmezetten board.txt (vagy a savetxt parancsnál megadott fájlnév).
   XML játékállás-mentés: alapértelmezetten savegame.xml (vagy a savexml parancsnál megadott fájlnév).

   Ranglista adatbázis: beágyazott H2 adatbázis (rushhour-db.mv.db), amely a játékosok győzelmeit csökkenő sorrendben tárolja és listázza.
   Naplófájl: rush-hour.log (a src/main/resources/logback.xml konfiguráció alapján).

8. Tesztelés

   A projekt JUnit 5 és Mockito alapú egységteszteket tartalmaz, amelyek lefedik az üzleti logikát (service), a parancskezelést (commands), a fájl-, XML- és H2 adatbázis-kezelést (persistence), valamint a konzolos felületet (ui).

   A tesztek futtatása:
   mvn test

   A JaCoCo kódlefedettségi jelentés a build után az alábbi helyen nyitható meg:
   target/site/jacoco/index.html

9. Készítette

   Név: Bartha Szabolcs
   Neptun kód: QVJI09

   Tantárgy: Programozási technológiák (BPI1116L / BMI1303L)
   Intézmény: Nyíregyházi Egyetem
   Készítés éve: 2026
