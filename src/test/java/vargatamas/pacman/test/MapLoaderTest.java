package vargatamas.pacman.test;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vargatamas.pacman.model.MapLoader;

import static org.junit.jupiter.api.Assertions.*;

class MapLoaderTest {

    private MapLoader mapLoader;
    private final int TILE_SIZE = 32;

    // Feltételezzük, hogy az easy.json létezik és betölthető, ha Unit teszt nem találja a fájlt hibát dob
    @BeforeEach
    void setUp() {
        try {
            mapLoader = new MapLoader(MapLoader.EASY_MAP, TILE_SIZE);
        } catch (Exception e) {
            fail("Nem sikerült betölteni a pályát a teszthez: " + e.getMessage());
        }
    }

    // 7. Teszt: Alagút funkció bal oldalon (Kimegy balra -> Jöjjön be jobbról)
    @Test
    void testWrapXIfNeeded_LeftToRight() {
        int boardWidth = mapLoader.getBoardWidth();
        int newX = mapLoader.wrapXIfNeeded(-TILE_SIZE, 5 * TILE_SIZE, TILE_SIZE);
        assertEquals(boardWidth - TILE_SIZE, newX);
    }

    // 8. Teszt: Alagút funkció jobb oldalon (Kimegy jobbra -> Jöjjön be balról)
    @Test
    void testWrapXIfNeeded_RightToLeft() {
        int boardWidth = mapLoader.getBoardWidth();
        int newX = mapLoader.wrapXIfNeeded(boardWidth, 5 * TILE_SIZE, TILE_SIZE);
        assertEquals(0, newX);
    }

    // 9. Teszt: Normál mozgás (Nem kell alagút)
    @Test
    void testWrapXIfNeeded_NoWrap() {
        int normalX = 100;
        int result = mapLoader.wrapXIfNeeded(normalX, 100, TILE_SIZE);
        assertEquals(normalX, result);
    }

    // 10. Teszt: Alapvető getterek helyessége
    @Test
    void testGetTileSize() {
        assertEquals(32, mapLoader.getTileSize());
        assertTrue(mapLoader.getBoardWidth() > 0);
        assertTrue(mapLoader.getBoardHeight() > 0);
    }

    // (Opcionális +1) Fal ütközés tesztelése
    // Ehhez tudnunk kell, hol van pontosan fal az easy.json-ben.
    // Pl. a (0,0) koordináta általában fal.
    @Test
    void testIsBlocked() {
        // A (0,0) sarok általában fal a pályákon
        boolean blocked = mapLoader.isBlocked(0, 0, TILE_SIZE);
        assertTrue(blocked, "A (0,0) koordinátának falnak kell lennie");
    }
}