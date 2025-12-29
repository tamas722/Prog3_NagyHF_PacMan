package vargatamas.pacman.model;

import com.google.gson.Gson;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A pályák betöltéséért és kezeléséért felelős osztály.
 *
 * Ez az osztály olvassa be a JSON fájlokat, értelmezi a pályákat, létrehozza a falakat,
 * pelleteket és a karakterek kezdőpozícióit. Szintén felelős a grafikus megjelenítésért (draw),
 * valamint az ütközésvizsgálatért (isBlocked) és a játéktéren belüli logika (evés) kezeléséért.
 */
public class MapLoader {
    public static final String EASY_MAP = "palyak/easy.json";
    public static final String MEDIUM_MAP = "palyak/medium.json";
    public static final String HARD_MAP = "palyak/hard.json";

    private static final int MAX_GHOSTS = 4;
    private final int tileSize;
    private final int rowCount;
    private final int columnCount;
    private final int boardWidth;
    private final int boardHeight;
    private final char[][] layout;
    private final boolean[][] pellets;
    private int pelletCount;
    private final boolean[] portalRows;
    private int pacmanStartX;
    private int pacmanStartY;
    private final Image wallSprite;
    private final Image pelletSprite;
    private final int collisionInset;
    private boolean[][] cherry;
    private final Image cherrySprite;

    /**
     * Belső osztály a JSON struktúra (név és sorok) leképezéséhez a Gson számára.
     */
    private static class MapData {
        String name;
        List<String> rows;
    }

    /**
     * Kényelmi konstruktor alapértelmezett (32px) csempemérettel.
     *
     * @param mapPath A betöltendő JSON fájl elérési útja.
     */
    public MapLoader(String mapPath) {
        this(mapPath, 32);
    }

    /**
     * Fő konstruktor: Betölti a pályát a megadott fájlból és inicializálja a térképet.
     *
     * @param mapPath  A betöltendő JSON fájl elérési útja (resources-on belül).
     * @param tileSize Egy rácsmező  mérete pixelben.
     * @throws IllegalArgumentException Ha a fájl nem található vagy hibás.
     * @throws RuntimeException         Ha I/O hiba történik olvasás közben.
     */
    public MapLoader(String mapPath, int tileSize) {
        this.tileSize = tileSize;
        this.collisionInset = Math.max(1, tileSize / 6);

        this.wallSprite = loadImage("pixelart/wall.png");
        this.pelletSprite = loadImage("pixelart/powerFood.png");
        this.cherrySprite = loadImage("pixelart/cherry.png");
        List<String> lines;

        InputStream is = getClass().getResourceAsStream("/" + mapPath);

        if (is == null) {
            throw new IllegalArgumentException("Map file not found in resources: " + mapPath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            Gson gson = new Gson();
            MapData mapData = gson.fromJson(reader, MapData.class);

            if (mapData == null || mapData.rows == null || mapData.rows.isEmpty()) {
                throw new IllegalArgumentException("Map file is invalid or empty: " + mapPath);
            }
            lines = mapData.rows;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load map: " + mapPath, e);
        }

        rowCount = lines.size();
        columnCount = lines.stream().mapToInt(String::length).max().orElse(0);
        layout = new char[rowCount][columnCount];
        pellets = new boolean[rowCount][columnCount];
        cherry = new boolean[rowCount][columnCount];
        portalRows = new boolean[rowCount];

        for (int r = 0; r < rowCount; r++) {
            String line = lines.get(r);
            for (int c = 0; c < columnCount; c++) {
                char ch = c < line.length() ? line.charAt(c) : 'X';
                layout[r][c] = ch;
                boolean hasPellet = ch == ' ';
                pellets[r][c] = hasPellet;
                if (hasPellet) {
                    pelletCount++;
                }

                boolean hasCherry = ch == 'C';
                cherry[r][c] = hasCherry;

                if (ch == 'P') {
                    pacmanStartX = c * tileSize;
                    pacmanStartY = r * tileSize;
                    pellets[r][c] = false;
                    if (hasPellet) {
                        pelletCount--;
                    }
                }
            }
            portalRows[r] = layout[r][0] == 'O' && layout[r][columnCount - 1] == 'O';
        }

        boardWidth = columnCount * tileSize;
        boardHeight = rowCount * tileSize;
    }


    /**
     * Segédmetódus kép betöltéséhez a resources mappából.
     *
     * @param relativePath A kép relatív elérési útja.
     * @return A betöltött Image objektum.
     */
    private Image loadImage(String relativePath) {
        return new ImageIcon(getClass().getResource("/" + relativePath)).getImage();
    }

    /**
     * Kirajzolja a teljes pályát (falakat és a még meglévő pelleteket és cseresznyéket) a grafikus felületre.
     *
     * @param g A grafikus kontextus.
     */
    public void draw(Graphics g) {
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                char tile = layout[r][c];
                int x = c * tileSize;
                int y = r * tileSize;

                if (tile == 'X') {
                    g.drawImage(wallSprite, x, y, tileSize, tileSize, null);
                } else if (hasPellet(r, c)) {
                    int pelletSize = tileSize / 2;
                    int offset = (tileSize - pelletSize) / 2;
                    g.drawImage(pelletSprite, x + offset, y + offset, pelletSize, pelletSize, null);
                }else if (hasCherry(r, c)) {
                    int cherrySize = (int) (tileSize * 0.8);
                    int offset = (tileSize - cherrySize) / 2;
                    g.drawImage(cherrySprite, x + offset, y + offset, cherrySize, cherrySize, null);
                }
            }
        }
    }

    /**
     * Ellenőrzi, hogy egy adott rácsmezőn van-e még ehető pellet.
     *
     * @param row A sor indexe.
     * @param col Az oszlop indexe.
     * @return Igaz, ha van pellet, egyébként hamis.
     */
    private boolean hasPellet(int row, int col) {
        return pellets[row][col];
    }

    /**
     * Ellenőrzi, hogy egy adott rácsmezőn van-e még ehető cseresznye.
     *
     * @param row A sor indexe.
     * @param col Az oszlop indexe.
     * @return Igaz, ha van cseresznye, egyébként hamis.
     */
    private boolean hasCherry(int row, int col) {
        return cherry[row][col];
    }

    /**
     * Megpróbál megenni egy pelletett az adott pixel-koordinátán.
     * Ha sikerül, eltávolítja a pöttyöt a pályáról és csökkenti a számlálót.
     *
     * @param x    A karakter X koordinátája.
     * @param y    A karakter Y koordinátája.
     * @param size A karakter mérete.
     * @return Igaz, ha sikerült enni, egyébként hamis.
     */
    public boolean consumePellet(int x, int y, int size) {
        int centerX = x + size / 2;
        int centerY = y + size / 2;
        int col = centerX / tileSize;
        int row = centerY / tileSize;
        if (row < 0 || row >= rowCount || col < 0 || col >= columnCount) {
            return false;
        }
        if (pellets[row][col]) {
            pellets[row][col] = false;
            if (pelletCount > 0) {
                pelletCount--;
            }
            return true;
        }
        return false;
    }

    /**
     * Megpróbál megenni egy cseresznyét az adott pixel-koordinátán.
     * Ha sikerül, eltávolítja a cseresznyét a pályáról.
     *
     * @param x    A karakter X koordinátája.
     * @param y    A karakter Y koordinátája.
     * @param size A karakter mérete.
     * @return Igaz, ha sikerült enni (bónusz pont és erő jár érte), egyébként hamis.
     */
    public boolean consumeCherry(int x, int y, int size) {
        int centerX = x + size / 2;
        int centerY = y + size / 2;
        int col = centerX / tileSize;
        int row = centerY / tileSize;
        if (row < 0 || row >= rowCount || col < 0 || col >= columnCount) {
            return false;
        }
        if (cherry[row][col]) {
            cherry[row][col] = false;
            return true;
        }
        return false;
    }

    /**
     * Ellenőrzi, hogy egy entitás ütközne-e fallal az adott pozícióban.
     * A vizsgálat az entitás négy sarkára történik, egy kisebb ráhagyással.
     *
     * @param x    A vizsgált X koordináta.
     * @param y    A vizsgált Y koordináta.
     * @param size Az entitás mérete.
     * @return Igaz, ha falba ütközne, egyébként hamis.
     */
    public boolean isBlocked(int x, int y, int size) {
        int inset = Math.min(collisionInset, size / 2);
        return isWallTile(x + inset, y + inset)
                || isWallTile(x + size - 1 - inset, y + inset)
                || isWallTile(x + inset, y + size - 1 - inset)
                || isWallTile(x + size - 1 - inset, y + size - 1 - inset);
    }

    /**
     * Ellenőrzi, hogy egy adott pixel-koordináta falra esik-e.
     *
     * @param pixelX Az X koordináta pixelben.
     * @param pixelY Az Y koordináta pixelben.
     * @return Igaz, ha a koordináta fal (vagy pálya széle, kivéve portál), egyébként hamis.
     */
    private boolean isWallTile(int pixelX, int pixelY) {
        int col = pixelX / tileSize;
        int row = pixelY / tileSize;
        if (row < 0 || row >= rowCount) {
            return true;
        }
        if (col < 0 || col >= columnCount) {
            return !portalRows[row];
        }
        return layout[row][col] == 'X';
    }

    /**
     * @return Igaz, ha van még a pályán ehető pellet, egyébként hamis (játék vége).
     */
    public boolean hasRemainingPellets() {
        return pelletCount > 0;
    }

    /**
     * Létrehozza a szellemeket a pályán megadott pozíciók alapján.
     * A karakterek ('r', 'b', 'p', 'o') jelölik a különböző típusú szellemeket.
     *
     * @return A létrehozott szellemek tömbje.
     */
    public Ghost[] createGhosts() {
        List<Ghost> list = new ArrayList<>();
        outer:
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                char t = layout[r][c];
                int x = c * tileSize;
                int y = r * tileSize;
                boolean added = false;
                switch (t) {
                    case 'r':
                        list.add(new Ghost(x, y, tileSize, "pixelart/redGhost.png", false));
                        added = true;
                        break;
                    case 'b':
                        list.add(new Ghost(x, y, tileSize, "pixelart/blueGhost.png", false));
                        added = true;
                        break;
                    case 'p':
                        list.add(new Ghost(x, y, tileSize, "pixelart/pinkGhost.png", false));
                        added = true;
                        break;
                    case 'o':
                        list.add(new Ghost(x, y, tileSize, "pixelart/orangeGhost.png", false));
                        added = true;
                        break;
                    default:
                        break;
                }
                if (added && list.size() >= MAX_GHOSTS) {
                    break outer;
                }
            }
        }
        return list.toArray(new Ghost[0]);
    }

    /** @return Pacman kezdő X koordinátája pixelben. */
    public int getPacmanStartX() { return pacmanStartX; }

    /** @return Pacman kezdő Y koordinátája pixelben. */
    public int getPacmanStartY() { return pacmanStartY; }

    /** @return Egy rácsmező mérete pixelben. */
    public int getTileSize() { return tileSize; }

    /** @return A játéktér teljes szélessége pixelben. */
    public int getBoardWidth() { return boardWidth; }

    /** @return A játéktér teljes magassága pixelben. */
    public int getBoardHeight() { return boardHeight; }

    /**
     * Kezeli a pálya szélein lévő átjárókat (alagutakat).
     * Ha a karakter kimegy az egyik oldalon, a túloldalon jelenik meg.
     *
     * @param x    A karakter X koordinátája.
     * @param y    A karakter Y koordinátája.
     * @param size A karakter mérete.
     * @return A korrigált X koordináta.
     */
    public int wrapXIfNeeded(int x, int y, int size) {
        int row = (y + size / 2) / tileSize;
        if (row < 0 || row >= rowCount || !portalRows[row]) {
            return x;
        }
        if (x + size <= 0) {
            return boardWidth - size;
        }
        if (x >= boardWidth) {
            return 0;
        }
        return x;
    }

    /**
     * Visszaadja a pelletek állapotát tartalmazó tömb másolatát (mentéshez).
     *
     * @return Egy logikai mátrix, ahol true = van pellet.
     */
    public boolean[][] getPelletStates() {
        boolean[][] states = new boolean[rowCount][columnCount];
        for (int r = 0; r < rowCount; r++) {
            System.arraycopy(pellets[r], 0, states[r], 0, columnCount);
        }
        return states;
    }

    /**
     * Visszaadja a cseresznyék állapotát tartalmazó tömb másolatát (mentéshez).
     *
     * @return Egy logikai mátrix, ahol true = van cseresznye.
     */
    public boolean[][] getCherryStates() {
        boolean[][] states = new boolean[rowCount][columnCount];
        for (int r = 0; r < rowCount; r++) {
            System.arraycopy(cherry[r], 0, states[r], 0, columnCount);
        }
        return states;
    }

    /**
     * Visszaállítja a pellletek állapotát egy mentett állapotból.
     * Újraszámolja a `pelletCount` értékét is.
     *
     * @param loadedPellets A betöltendő állapotot tartalmazó mátrix.
     */
    public void setPelletStates(boolean[][] loadedPellets) {
        this.pelletCount = 0;
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                this.pellets[r][c] = loadedPellets[r][c];
                if (this.pellets[r][c]) {
                    this.pelletCount++;
                }
            }
        }
    }


    /**
     * Visszaállítja a cseresznyék állapotát egy mentett állapotból.
     *
     * @param loadedCherries A betöltendő állapotot tartalmazó mátrix.
     */
    public void setCherryStates(boolean[][] loadedCherries) {
        if(loadedCherries == null) return;
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                this.cherry[r][c] = loadedCherries[r][c];
            }
        }
    }
}