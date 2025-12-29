package vargatamas.pacman.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.Writer;

/**
 * A toplista (High Score) kezeléséért felelős osztály.
 *
 * Ez az osztály végzi az elért eredmények (név és idő) tárolását, betöltését, mentését
 * és rendezését. A pontszámokat egy helyi szöveges fájlban ("leaderboard.txt") tárolja,
 * valamint képes JSON formátumban is exportálni az adatokat.
 * A toplista nehézségi szintenként van csoportosítva, és szintenként a legjobb 3 eredményt őrzi meg.
 */
public class HighScoreManager {
    private static final String SCORE_FILE = "leaderboard.txt";
    private final Map<Difficulty, List<ScoreEntry>> scores = new EnumMap<>(Difficulty.class);
    private final Path scorePath;

    /**
     * Konstruktor: Inicializálja a pontszám-tárolót és betölti a korábbi eredményeket.
     *
     * Létrehozza az üres listákat minden nehézségi szinthez, beállítja a fájl elérési útvonalát,
     * majd meghívja a loadScores metódust a fájlbeolvasáshoz.
     */
    public HighScoreManager() {
        for (Difficulty diff : Difficulty.values()) {
            scores.put(diff, new ArrayList<>());
        }
        scorePath = Path.of(SCORE_FILE);
        loadScores();
    }

    /**
     * Betölti az elmentett pontszámokat a szöveges fájlból.
     *
     * Ha a fájl nem létezik, létrehoz egy üreset.
     * A fájl formátuma soronként:  NEHÉZSÉG;NÉV;IDŐ.
     * A beolvasott adatokat a memóriában lévő scores map-be tölti, majd rendezi őket.
     */
    private void loadScores() {
        try {
            if (!Files.exists(scorePath)) {
                Files.createFile(scorePath);
                return;
            }
            List<String> lines = Files.readAllLines(scorePath);
            for (String line : lines) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(";", 3);
                if (parts.length != 3) {
                    continue;
                }
                Difficulty diff = Difficulty.valueOf(parts[0]);
                String name = parts[1];
                long time = Long.parseLong(parts[2]);
                scores.computeIfAbsent(diff, k -> new ArrayList<>()).add(new ScoreEntry(name, time));
            }
            for (Difficulty diff : Difficulty.values()) {
                trimAndSort(diff);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Visszaadja az adott nehézségi szinthez tartozó legjobb eredményeket.
     *
     * @param difficulty A lekérendő nehézségi szint.
     * @return A  ScoreEntry objektumok módosíthatatlan listája (Toplista).
     */
    public List<ScoreEntry> getTopScores(Difficulty difficulty) {
        return Collections.unmodifiableList(scores.get(difficulty));
    }

    /**
     * Új eredményt rögzít a toplistában.
     *
     * Hozzáadja az új eredményt a megfelelő listához, rendezi a listát,
     * megtartja a legjobb 3-at, majd elmenti a változásokat a fájlba.
     *
     * @param difficulty    A teljesített nehézségi szint.
     * @param playerName    A játékos neve.
     * @param elapsedMillis Az elért időeredmény milliszekundumban.
     */
    public void recordScore(Difficulty difficulty, String playerName, long elapsedMillis) {
        List<ScoreEntry> list = scores.get(difficulty);
        list.add(new ScoreEntry(playerName, elapsedMillis));
        trimAndSort(difficulty);
        saveScores();
    }

    /**
     * Rendezi a pontszámokat és levágja a felesleget.
     * <p>
     * Az eredményeket idő szerint növekvő sorrendbe rendezi (a kisebb idő jobb),
     * és csak az első 3 helyezettet tartja meg a listában.
     *
     * @param difficulty A rendezendő nehézségi szint.
     */
    private void trimAndSort(Difficulty difficulty) {
        List<ScoreEntry> list = scores.get(difficulty);
        list.sort((a, b) -> Long.compare(a.timeMillis, b.timeMillis));
        while (list.size() > 3) {
            list.remove(list.size() - 1);
        }
    }

    /**
     * Elmenti az aktuális toplistát a szöveges fájlba.
     *
     * Felülírja a "leaderboard.txt" fájlt a memóriában lévő aktuális adatokkal,
     *  NEHÉZSÉG;NÉV;IDŐ formátumban.
     */
    private void saveScores() {
        List<String> lines = new ArrayList<>();
        for (Difficulty diff : Difficulty.values()) {
            for (ScoreEntry entry : scores.get(diff)) {
                lines.add(diff.name() + ";" + entry.name + ";" + entry.timeMillis);
            }
        }
        try {
            Files.write(scorePath, lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Egy játékos eredményét (név és idő) tároló segédosztály.
     */
    public static class ScoreEntry {
        public final String name;
        public final long timeMillis;

        /**
         * Konstruktor: Létrehoz egy új bejegyzést.
         *
         * @param name       A játékos neve.
         * @param timeMillis Az elért idő milliszekundumban.
         */
        public ScoreEntry(String name, long timeMillis) {
            this.name = name;
            this.timeMillis = timeMillis;
        }

        /**
         * Formázott idő formátumot állít elő az eltelt időből.
         *
         * @return Az idő "pp:mp.sz" formátumban (pl. "01:23.45").
         */
        public String formattedTime() {
            long minutes = timeMillis / 60000;
            long seconds = (timeMillis / 1000) % 60;
            long centiseconds = (timeMillis / 10) % 100;
            return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds);
        }
    }

    /**
     * Exportálja a teljes toplistát JSON formátumban.
     *
     * A Gson könyvtár segítségével a memóriában lévő adatokat egy "leaderboard_export.json"
     * fájlba írja ki, olvashatóan formázva (pretty printing).
     */
    public void exportLeaderboardToJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new FileWriter("leaderboard_export.json")) {
            gson.toJson(scores, writer);
            System.out.println("Export successful: leaderboard_export.json");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error during JSON export!");
        }
    }
}