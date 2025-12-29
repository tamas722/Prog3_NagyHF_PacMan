package vargatamas.pacman.model;

import java.awt.*;
import java.awt.event.*;

/**
 * A játékos által irányított karakter (Pacman) osztálya.
 *
 * Ez az osztály az Entity leszármazottja. Felelős a felhasználói bemenet (billentyűzet)
 * kezeléséért, a karakter mozgatásáért, a falakkal való ütközés detektálásáért,
 * valamint a megfelelő irányú sprite (kép) megjelenítéséért.
 */
public class Pacman extends Entity {
    /** A vízszintes mozgás iránya (-speed, 0, +speed). */
    private int dx = 0;
    /** A függőleges mozgás iránya (-speed, 0, +speed). */
    private int dy = 0;

    private final Image upSprite;
    private final Image downSprite;
    private final Image leftSprite;
    private final Image rightSprite;


    /**
     * Konstruktor: Létrehoz egy Pacman karaktert a megadott pozícióban.
     *
     * Betölti a négy lehetséges mozgási irányhoz tartozó képeket (fel, le, balra, jobbra),
     * és beállítja az alapértelmezett (jobbra néző) kinézetet.
     *
     * @param x    A kezdő X koordináta pixelben.
     * @param y    A kezdő Y koordináta pixelben.
     * @param size A karakter mérete (szélesség és magasság) pixelben.
     */
    public Pacman(int x, int y, int size) {
        super(x, y, size);
        upSprite = loadImage("pixelart/pacmanUp.png");
        downSprite = loadImage("pixelart/pacmanDown.png");
        leftSprite = loadImage("pixelart/pacmanLeft.png");
        rightSprite = loadImage("pixelart/pacmanRight.png");
        sprite = rightSprite;
    }


    /**
     * Frissíti Pacman pozícióját a jelenlegi sebességvektor (dx, dy) alapján.
     *
     * Ellenőrzi, hogy a tervezett új pozíció falba ütközik-e. Ha nem, akkor lépteti a karaktert.
     * Kezeli a pálya szélein lévő "alagutakat" is (ha kimegy balra, bejön jobbra).
     *
     * @param map    A pálya objektum a falak ellenőrzéséhez.
     * @param pacman Ez a paraméter itt nem használt, csak az ősosztály (Entity)
     * absztrakt metódusa miatt szükséges.
     */
    @Override
    public void update(MapLoader map, Pacman pacman) {
        int newX = x + dx;
        int newY = y + dy;
        if (!map.isBlocked(newX, newY, size)) {
            x = newX;
            y = newY;
            x = map.wrapXIfNeeded(x, y, size);
        }
    }


    /**
     * Kirajzolja Pacmant a grafikus felületre.
     * Meghívja az ősosztály Entity draw  metódusát.
     *
     * @param g A grafikus kontextus.
     */
    @Override
    public void draw(Graphics g) {
        super.draw(g);
    }


    /**
     * Feldolgozza a billentyűzet eseményeket és beállítja a mozgási irányt.
     *
     * Támogatja a WASD és a Nyíl gombokat is. A gombnyomás hatására
     * megváltoztatja a sebességvektort (dx, dy) és a karakter képét (sprite)
     * a megfelelő irányba.
     *
     * @param e A lenyomott billentyű eseménye.
     */
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                setDirection(0, -speed, upSprite);
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                setDirection(0, speed, downSprite);
                break;
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                setDirection(-speed, 0, leftSprite);
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                setDirection(speed, 0, rightSprite);
                break;
            default:
                break;
        }
    }


    /**
     * Segédmetódus az irány és a kép egyidejű beállítására.
     *
     * @param dx         Az új vízszintes sebesség.
     * @param dy         Az új függőleges sebesség.
     * @param nextSprite Az új irányhoz tartozó kép.
     */
    private void setDirection(int dx, int dy, Image nextSprite) {
        this.dx = dx;
        this.dy = dy;
        this.sprite = nextSprite;
    }


    /**
     * Visszaállítja Pacmant az alapállapotba (pl. életvesztés után).
     * <
     * A karakter visszakerül a kezdőpozícióba, a mozgása megáll (dx=0, dy=0),
     * és a képe visszaáll az alapértelmezett jobbra nézőre.
     */
    public void reset() {
        resetPosition();
        dx = 0;
        dy = 0;
        sprite = rightSprite;
    }
}
