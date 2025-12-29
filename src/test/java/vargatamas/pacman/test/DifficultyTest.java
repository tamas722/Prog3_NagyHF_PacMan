package vargatamas.pacman.test;

import org.junit.Test;
import vargatamas.pacman.model.Difficulty;
import vargatamas.pacman.model.MapLoader;

import static org.junit.jupiter.api.Assertions.*;

public class DifficultyTest {

    // 1. Teszt: Ellenőrzi, hogy a nehézségi szintekhez jó sebesség tartozik-e
    @Test
    public void testGhostSpeedValues() {
        assertEquals(2, Difficulty.EASY.getGhostSpeed(), "Easy sebességnek 2-nek kell lennie");
        assertEquals(4, Difficulty.MEDIUM.getGhostSpeed(), "Medium sebességnek 4-nek kell lennie");
        assertEquals(6, Difficulty.HARD.getGhostSpeed(), "Hard sebességnek 6-nak kell lennie");
    }

    // 2. Teszt: Ellenőrzi, hogy a fájl útvonalak helyesek-e (nem null és nem üres)
    @Test
    public void testMapPathsNotNull() {
        assertNotNull(Difficulty.EASY.getMapPath());
        assertFalse(Difficulty.EASY.getMapPath().isEmpty());

        assertEquals(MapLoader.HARD_MAP, Difficulty.HARD.getMapPath());
    }

    // 3. Teszt: Enum integritás teszt (léteznek-e az értékek)
    @Test
    public void testEnumIntegrity() {
        Difficulty[] values = Difficulty.values();
        assertEquals(3, values.length, "Pontosan 3 nehézségi szintnek kell lennie");
    }
}