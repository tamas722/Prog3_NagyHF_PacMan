package vargatamas.pacman.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * A játékállások mentéséért és betöltéséért felelős segédosztály.
 * <p>
 * Ez az osztály végzi a  GameState objektumok szerializációját (JSON formátumba írását)
 * és deszerializációját (visszaolvasását) a Google Gson könyvtár segítségével.
 * A mentéseket helyi JSON fájlokban tárolja a projekt gyökérmappájában, minden nehézségi szinthez külön fájlban.
 */
public class SaveManager {

    /**
     * A Gson példány, amely a JSON konverziót végzi.
     */
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Segédmetódus a mentési fájl nevének előállításához a nehézségi szint alapján.
     *
     * @param difficulty A nehézségi szint.
     * @return A generált fájlnév (pl. "save_HARD.json").
     */
    private static String getFileName(Difficulty difficulty) {
        return "save_" + difficulty.name() + ".json";
    }

    /**
     * Törli az összes korábbi mentési fájlt a lemezről.
     *
     * Ezt a metódust  a program indításakor hívodik meg, hogy biztosítsuk
     * a "tiszta lapot" (hogy ne maradjanak beragadt mentések egy előző futásból.
     */
    public static void cleanupSaves() {
        for (Difficulty d : Difficulty.values()) {
            try {
                Files.deleteIfExists(Paths.get(getFileName(d)));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Ellenőrzi, hogy létezik-e mentés az adott nehézségi szinthez.
     *
     * @param difficulty A vizsgált nehézségi szint.
     * @return  true, ha a fájl létezik, egyébként false.
     */
    public static boolean hasSave(Difficulty difficulty) {
        return Files.exists(Paths.get(getFileName(difficulty)));
    }

    /**
     * Elmenti az aktuális játékállapotot egy JSON fájlba.
     *
     * @param difficulty A nehézségi szint (ez határozza meg a fájlnevet).
     * @param state      A menteni kívánt adatokat tartalmazó objektum (pontszám, életek, pozíciók).
     */
    public static void saveGame(Difficulty difficulty, GameState state) {
        try (Writer writer = new FileWriter(getFileName(difficulty))) {
            gson.toJson(state, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Betölti a játékállapotot a JSON fájlból.
     *
     * @param difficulty A nehézségi szint (ez határozza meg a fájlnevet).
     * @return A visszaállított GameState objektum, vagy null,
     * ha a fájl nem létezik vagy hiba történt az olvasáskor.
     */
    public static GameState loadGame(Difficulty difficulty) {
        if (!hasSave(difficulty)) return null;

        try (Reader reader = new FileReader(getFileName(difficulty))) {
            return gson.fromJson(reader, GameState.class);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}