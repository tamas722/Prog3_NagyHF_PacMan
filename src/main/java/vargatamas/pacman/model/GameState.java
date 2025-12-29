package vargatamas.pacman.model;

import java.awt.Point;
import java.util.List;

/**
 * A játék mentett állapotát reprezentáló  osztály (Data Transfer Object).
 *
 * Ez az osztály szolgál "konténerként" az adatok számára a mentés és betöltés során.
 * Nem tartalmaz logikát, csak a játék azon pillanatnyi adatait tárolja,
 * amelyek szükségesek a játékmenet pontos folytatásához (szerializációhoz).
 * A Gson könyvtár ezt az osztályt alakítja át JSON formátummá.
 */
public class GameState {

    public int score;
    public int lives;
    public long elapsedTime;
    public int pacmanX;
    public int pacmanY;
    public Difficulty difficulty;
    public List<Point> ghostPositions;
    public boolean[][] pellets;
    public boolean[][] cherries;
}