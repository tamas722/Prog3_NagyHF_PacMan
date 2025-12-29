package vargatamas.pacman.model;

import javax.swing.*;
import java.awt.*;

/**
 * A játékban szereplő mozgó entitások (pl. Pacman, Szellemek) absztrakt ősosztálya.
 *
 * Ez az osztály tartalmazza a minden karakterre jellemző közös tulajdonságokat,
 * mint a pozíció (x, y), méret, sebesség, grafikus megjelenés (sprite) és a kirajzolási logika.
 * A specifikus mozgási logikát a leszármazott osztályoknak kell implementálniuk.
 */
public abstract class Entity {

    protected int x;
    protected int y;
    protected int size;
    protected int speed = 4;
    protected Image sprite;
    protected final int startX;
    protected final int startY;


    /**
     * Konstruktor: Inicializálja az entitást a megadott pozícióval és mérettel.
     * Eltárolja a kezdőpozíciókat a későbbi visszaállításhoz.
     *
     * @param x    A kezdő X koordináta.
     * @param y    A kezdő Y koordináta.
     * @param size Az entitás mérete.
     */
    public Entity(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.startX = x;
        this.startY = y;
    }


    /**
     * Frissíti az entitás állapotát (mozgás, logika).
     *
     * Ezt a metódust a leszármazottaknak kötelező implementálniuk, mivel
     * a Pacman és a Szellemek mozgási logikája eltérő.
     *
     * @param map    A pályát tartalmazó objektum a falak és ütközések ellenőrzéséhez.
     * @param pacman A Pacman objektum (szellemek esetén az üldözéshez szükséges).
     */
    public abstract void update(MapLoader map, Pacman pacman);


    /**
     * Kirajzolja az entitást a grafikus felületre az aktuális pozíciójában.
     *
     * @param g A grafikus kontextus.
     */
    public void draw(Graphics g) {
        if (sprite != null) {
            g.drawImage(sprite, x, y, size, size, null);
        }
    }


    /**
     * Segédmetódus képek betöltéséhez az erőforrásokból.
     *
     * @param relativePath A kép relatív elérési útja (pl. "pixelart/image.png").
     * @return A betöltött Image objektum.
     */
    protected Image loadImage(String relativePath) {
        return new ImageIcon(getClass().getResource("/" + relativePath)).getImage();
    }

    /**
     * Beállítja az entitás mozgási sebességét.
     *
     * @param speed Az új sebesség érték.
     */
    public void setSpeed(int speed) {
        this.speed = speed;
    }

    /**
     * Visszaadja az entitás befoglaló téglalapját (hitbox) ütközésvizsgálathoz.
     *
     * @return Egy Rectangle objektum, amely lefedi az entitás területét.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }


    /**
     * @return Az aktuális X koordináta.
     */
    public int getX() {
        return x;
    }


    /**
     * @return Az aktuális Y koordináta.
     */
    public int getY() {
        return y;
    }


    /**
     * @return Az entitás mérete.
     */
    public int getSize() {
        return size;
    }

    /**
     * Beállítja az entitás X koordinátáját (pl. mentés visszatöltésekor).
     *
     * @param x Az új X koordináta.
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Beállítja az entitás Y koordinátáját (pl. mentés visszatöltésekor).
     *
     * @param y Az új Y koordináta.
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Visszaállítja az entitást az eredeti kezdőpozíciójára (startX, startY).
     * Általában játékos halálakor vagy újraindításkor használatos.
     */
    protected void resetPosition() {
        x = startX;
        y = startY;
    }
}