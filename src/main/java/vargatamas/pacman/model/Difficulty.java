package vargatamas.pacman.model;

/**
 * A játék nehézségi szintjeit reprezentáló felsorolás (Enum).
 *
 * Ez az enum tárolja a különböző nehézségi szintekhez tartozó beállításokat,
 * mint például a megjelenített név, a betöltendő pályafájl elérési útvonala
 * és a szellemek mozgási sebessége.
 */
public enum Difficulty {


    EASY("Easy", MapLoader.EASY_MAP, 2),
    MEDIUM("Medium", MapLoader.MEDIUM_MAP, 4),
    HARD("Hard", MapLoader.HARD_MAP, 6);

    private final String displayName;
    private final String mapPath;
    private final int ghostSpeed;


    /**
     * Konstruktor: Inicializálja a nehézségi szintet a megadott paraméterekkel.
     *
     * @param displayName A felhasználói felületen megjelenő név.
     * @param mapPath     A pályát tartalmazó JSON fájl elérési útja.
     * @param ghostSpeed  A szellemek mozgási sebessége.
     */
    Difficulty(String displayName, String mapPath, int ghostSpeed) {
        this.displayName = displayName;
        this.mapPath = mapPath;
        this.ghostSpeed = ghostSpeed;
    }

    /**
     * Visszaadja a nehézségi szint megjelenített nevét.
     *
     * @return A szint neve (pl. "Easy").
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Visszaadja a nehézségi szinthez tartozó pálya fájl elérési útvonalát.
     *
     * @return A JSON térképfájl relatív elérési útja.
     */
    public String getMapPath() {
        return mapPath;
    }

    /**
     * Visszaadja a szellemek sebességét ezen a szinten.
     *
     * @return A sebesség egész számként.
     */
    public int getGhostSpeed() {
        return ghostSpeed;
    }
}