package vargatamas.pacman.model;

import java.awt.*;
import java.util.Random;


/**
 * A szellem  osztály
 *
 * Ez az osztály reprezentálja a játékban szereplő összes szellemet. Felelős a mozgási logikáért,
 * az intelligens útvonalkeresésért, valamint az "ijedt" (ehető) állapot kezeléséért.
 *
 */
public  class Ghost extends Entity {
    private boolean frightened = false;
    private final Image normalSprite;
    private final Image scaredSprite;
    private final Random random = new Random();
    private int dx;
    private int dy;
    private final boolean rowBound;

    /**
     * Konstruktor: Létrehoz egy új szellemet a megadott paraméterekkel.
     *
     * Betölti a szellem normál és ijedt állapotához tartozó képeket.
     *
     * @param x          A kezdő X koordináta pixelben.
     * @param y          A kezdő Y koordináta pixelben.
     * @param size       A szellem mérete (szélesség és magasság).
     * @param spritePath A szellem normál képfájljának elérési útvonala.
     * @param rowBound   Meghatározza a mozgás típusát:  true esetén csak vízszintesen mozog (kötött),
     *  false esetén szabadon üldözi Pacmant.
     */
    public Ghost(int x, int y, int size, String spritePath, boolean rowBound) {
        super(x, y, size);
        this.normalSprite = loadImage(spritePath);
        this.scaredSprite = loadImage("pixelart/scaredGhost.png");
        this.sprite = loadImage(spritePath);
        this.rowBound = rowBound;
    }

    /**
     * Frissíti a szellem állapotát az aktuális játékciklusban.
     *
     * Ha a szellem ijedt állapotban van (`frightened`), a sebessége lecsökken.
     * A beállított `rowBound` értéktől függően választja ki a megfelelő mozgási stratégiát.
     *
     * @param map    A pályát reprezentáló objektum a falak és határok ellenőrzéséhez.
     * @param pacman A Pacman objektum, amely a célpontot jelenti az üldözéshez (vagy meneküléshez).
     */
    @Override
    public void update(MapLoader map, Pacman pacman) {
        int originalSpeed = speed;
        if (frightened) {
            speed = Math.max(1, speed / 2);
        }

        if (rowBound) {
            updateRowBound(map);
        } else {
            updateFreeRoam(map, pacman);
        }

        speed = originalSpeed;
    }

    /**
     * Kezeli a szabad mozgás logikáját (Free Roam).
     *
     * Ebben a módban a szellem aktívan próbálja megközelíteni Pacmant.
     * Ha a szellem áll, vagy falba ütközne, új irányt választ az intelligens algoritmus segítségével.
     * Kezeli a pálya szélein való átlépést is.
     *
     * @param map    A pálya objektum.
     * @param pacman A célpont.
     */
    private void updateFreeRoam(MapLoader map, Pacman pacman) {
        if (dx == 0 && dy == 0) {
            pickSmartDirection(map, pacman);
        }

        int newX = x + dx;
        int newY = y + dy;

        if (map.isBlocked(newX, newY, size)) {
            pickSmartDirection(map, pacman);
        } else {
            x = map.wrapXIfNeeded(newX, newY, size);
            y = newY;
        }
    }

    /**
     * Kezeli a sorhoz kötött mozgás logikáját (Row Bound).
     *
     * Ebben a módban a szellem csak vízszintesen mozog. Ha falba ütközik,
     * automatikusan megfordul. Kezdéskor véletlenszerű irányt választ.
     *
     * @param map A pálya objektum.
     */
    private void updateRowBound(MapLoader map) {
        if (dx == 0) {
            dx = random.nextBoolean() ? speed : -speed;
        }

        int newX = x + dx;
        if (map.isBlocked(newX, y, size)) {
            dx = -dx;
        } else {
            x = map.wrapXIfNeeded(newX, y, size);
        }
    }

    /**
     * Kiválasztja az optimális mozgási irányt a heurisztikus(mi tárgyból áthozva) keresés alapján.
     *
     * A metódus megvizsgálja a lehetséges irányokat, és kiszámítja a távolságot a szellem és Pacman között.
     *
     * Normál mód:Azt az irányt választja, amely a legkisebb távolságot eredményezi (üldözés).
     * Ijedt mód: Azt az irányt választja, amely a legnagyobb< távolságot eredményezi (menekülés).
     *
     * @param map    A pálya objektum a falak vizsgálatához.
     * @param pacman A célpont, akinek a koordinátáihoz viszonyítunk.
     */
    private void pickSmartDirection(MapLoader map, Pacman pacman) {
        int[][] dirs = {
                {speed, 0}, {-speed, 0}, {0, speed}, {0, -speed}
        };

        int bestDx = 0;
        int bestDy = 0;
        boolean foundPath = false;
        double bestDistanceSoFar = frightened ? -1.0 : Double.MAX_VALUE;

        for (int[] dir : dirs) {
            int tryDx = dir[0];
            int tryDy = dir[1];

            if (!map.isBlocked(x + tryDx, y + tryDy, size)) {

                double currentDistance = Math.hypot((x + tryDx) - pacman.getX(), (y + tryDy) - pacman.getY());

                if (frightened) {
                    if (currentDistance > bestDistanceSoFar) {
                        bestDistanceSoFar = currentDistance;
                        bestDx = tryDx;
                        bestDy = tryDy;
                        foundPath = true;
                    }
                } else {
                    if (currentDistance < bestDistanceSoFar) {
                        bestDistanceSoFar = currentDistance;
                        bestDx = tryDx;
                        bestDy = tryDy;
                        foundPath = true;
                    }
                }
            }
        }

        if (foundPath) {
            dx = bestDx;
            dy = bestDy;
        } else {
            dx = 0;
            dy = 0;
        }
    }


    /**
     * Visszaadja, hogy a szellem jelenleg ijedt (ehető) állapotban van-e.
     *
     * @return true, ha ijedt, egyébként false.
     */
    public boolean isFrightened() {
        return frightened;
    }

    /**
     * Beállítja a szellemet  ijedt állapotba.
     *
     * Az állapotváltozáskor a szellem kinézete (sprite) is megváltozik:
     * ijedt állapotban a "scared" képet, normál állapotban az eredeti képet használja.
     *
     * @param frightened Az új állapot (igaz/hamis).
     */
    public void setFrightened(boolean frightened) {
        this.frightened = frightened;
        this.sprite = frightened ? scaredSprite : normalSprite;
    }

    /**
     * Visszaállítja a szellemet az eredeti kezdőpozíciójára és alapállapotába.
     *
     * A pozíció visszaállítása mellett a sebességvektort nullázza,
     * és az ijedt állapotot kikapcsolja (visszavált normál kinézetre).
     */
    public void reset() {
        resetPosition();
        dx = 0;
        dy = 0;
        setFrightened(false);
    }
}