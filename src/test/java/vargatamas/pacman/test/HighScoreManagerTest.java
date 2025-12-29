package vargatamas.pacman.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vargatamas.pacman.model.Difficulty;
import vargatamas.pacman.model.HighScoreManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreManagerTest {

    private HighScoreManager manager;

    // Minden teszt előtt tiszta lappal indítunk
    @BeforeEach
    void setUp() {

        manager = new HighScoreManager();
    }

    // 4. Teszt: Az idő formázása (mm:ss.ms) helyes-e?
    @Test
    void testScoreEntryFormattedTime() {
        HighScoreManager.ScoreEntry entry = new HighScoreManager.ScoreEntry("Tester", 65432);
        assertEquals("01:05.43", entry.formattedTime());
        HighScoreManager.ScoreEntry entry2 = new HighScoreManager.ScoreEntry("Fast", 500);
        assertEquals("00:00.50", entry2.formattedTime());
    }

    // 5. Teszt: A lista rendezése (a kisebb idő legyen elöl)
    @Test
    void testSortingLogic() {
        manager.recordScore(Difficulty.EASY, "Lassú", 50000);
        manager.recordScore(Difficulty.EASY, "Gyors", 10000);
        manager.recordScore(Difficulty.EASY, "Közepes", 30000);

        List<HighScoreManager.ScoreEntry> topScores = manager.getTopScores(Difficulty.EASY);

        assertEquals("Gyors", topScores.get(0).name);
        assertEquals(10000, topScores.get(0).timeMillis);
        assertEquals("Lassú", topScores.get(2).name);
    }

    // 6. Teszt: Csak a Top 3 marad meg? (Trim funkció)
    @Test
    void testTop3Limit() {
        for (int i = 1; i <= 5; i++) {
            manager.recordScore(Difficulty.MEDIUM, "Player" + i, i * 1000);
        }

        List<HighScoreManager.ScoreEntry> topScores = manager.getTopScores(Difficulty.MEDIUM);
        assertEquals(3, topScores.size(), "A toplistának maximum 3 elemet kell tartalmaznia");
        assertEquals(1000, topScores.get(0).timeMillis);
        assertEquals(3000, topScores.get(2).timeMillis);
    }
}