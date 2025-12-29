package vargatamas.pacman.controller;

import vargatamas.pacman.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


/**
 * A játékmenetért felelős fő panel osztály.
 * Ez az osztály felel a játékciklus  futtatásáért, a grafika kirajzolásáért,
 * a felhasználói bemenet (billentyűzet) kezeléséért és a játéklogika (ütközések, pontszerzés)
 * vezérléséért.
 */

public class GamePanel extends JPanel implements ActionListener {

    /**
     * Interfész a GamePanel és a GameFrame közötti kommunikációhoz.
     */
    public interface GameListener {

        /**
         * Akkor hívódik meg, ha a játékos sikeresen teljesítette a pályát.
         *
         * @param difficulty    A teljesített nehézségi szint.
         * @param playerName    A játékos neve.
         * @param elapsedMillis A játék teljesítéséhez szükséges idő ezredmásodpercben.
         */

        void onGameWon(Difficulty difficulty, String playerName, long elapsedMillis);

        /**
         * Akkor hívódik meg, ha a játékos elvesztette az összes életét.
         *
         * @param difficulty A játszott nehézségi szint.
         * @param playerName A játékos neve.
         */
        void onGameOver(Difficulty difficulty, String playerName);

        /**
         * Akkor hívódik meg, ha a játékos a menübe való visszalépést választja.
         */
        void onExitToMenu();
    }


    private static final int TIMER_DELAY_MS = 50;
    private static final int PELLET_SCORE = 10;
    private static final int GHOST_EAT_SCORE = 200;
    private static final int CHERRY_SCORE = 50;
    private static final int POWERUP_D = 10000;
    private long powerUpEndTime = 0;
    private MapLoader map;
    private Pacman pacman;
    private Ghost[] ghosts;
    private Timer timer;
    private int score;
    private int lives;
    private final Image heartSprite;
    private long elapsedMillis;
    private long movementTimerStart;
    private boolean movementTimerRunning;
    private final Difficulty difficulty;
    private final String playerName;
    private final GameListener listener;
    private boolean sessionEnded;
    private boolean victory;


    /**
     * Konstruktor: Inicializálja a játékpanelt, betölti a pixelartokat és elindítja a játékot.
     *
     * @param difficulty A felhasználó által választott nehézségi szint.
     * @param playerName A felhasználó által megadott játékosnév.
     * @param listener   A GameFrame implementációja, amely kezeli a játék végét vagy a kilépést.
     */

    public GamePanel(Difficulty difficulty, String playerName, GameListener listener) {
        this.difficulty = difficulty;
        this.playerName = playerName;
        this.listener = listener;

        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(new KeyHandler());
        heartSprite = new ImageIcon(getClass().getResource("/pixelart/heart.png")).getImage();
        lives = 3;
        score = 0;
        loadLevel();

        setPreferredSize(new Dimension(map.getBoardWidth(), map.getBoardHeight()));

        timer = new Timer(TIMER_DELAY_MS, this);
        timer.start();
    }


    /**
     * Betölti a pályát  a karakteret és beállítja a szellemek sebességét a nehézségi szint alapján.
     *
     * Ha létezik korábbi mentés ehhez a nehézséghez, akkor visszaállítja
     * a mentett állapotot (pontszám, pozíciók, életek).
     */
    private void loadLevel() {
        map = new MapLoader(difficulty.getMapPath());
        pacman = new Pacman(map.getPacmanStartX(), map.getPacmanStartY(), map.getTileSize());
        ghosts = map.createGhosts();

        int currentSpeed = difficulty.getGhostSpeed();
        for (Ghost ghost : ghosts) {
            ghost.setSpeed(currentSpeed);
        }

        if (SaveManager.hasSave(difficulty)) {
            GameState state = SaveManager.loadGame(difficulty);

            if (state != null) {
                this.score = state.score;
                this.lives = state.lives;
                this.elapsedMillis = state.elapsedTime;

                pacman.setX(state.pacmanX);
                pacman.setY(state.pacmanY);

                map.setPelletStates(state.pellets);

                if (state.cherries != null) {
                    map.setCherryStates(state.cherries);
                }

                for (int i = 0; i < ghosts.length && i < state.ghostPositions.size(); i++) {
                    Point p = state.ghostPositions.get(i);
                    ghosts[i].setX(p.x);
                    ghosts[i].setY(p.y);
                }
            }
        }

        revalidate();
        requestFocusInWindow();
    }


    /**
     * Felülírja a JPanel kirajzoló metódusát a játékelemek megjelenítéséhez.
     *
     * @param g A grafikus kontextus, amire rajzolunk.
     */

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        map.draw(g);
        pacman.draw(g);
        for (Ghost gh : ghosts) {
            gh.draw(g);
        }

        drawHud(g);
    }


    /**
     * Kirajzolja a HUD-ot , azaz a pontszámot, időt és életeket.
     *
     * @param g A grafikus kontextus.
     */
    private void drawHud(Graphics g) {
        int scoreX = drawHearts(g);
        drawScoreAndTimer(g, scoreX);
    }


    /**
     * Kirajzolja a játékos hátralévő életeit szív ikonokkal.
     *
     * @param g A grafikus kontextus.
     * @return Az X koordináta, ahol a szívek sora véget ér, és ahonnét lehet a pontszámok kirajzolását kezdeni.
     */
    private int drawHearts(Graphics g) {
        int heartSize = Math.max(16, map.getTileSize() - 8);
        int y = 4;
        int x = 10;
        for (int i = 0; i < lives; i++) {
            g.drawImage(heartSprite, x, y, heartSize, heartSize, null);
            x += heartSize + 6;
        }
        return x;
    }


    /**
     * Kirajzolja az aktuális pontszámot és az eltelt időt.
     *
     * @param g          A grafikus kontextus.
     * @param leftOffset Az bal oldali érték amitől lehet kezdeni a kirajzolást.
     */
    private void drawScoreAndTimer(Graphics g, int leftOffset) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        int textY = 20;
        if (sessionEnded) {
            String text = (victory ? "Level Complete!" : "Game Over!") + " Score: " + score;
            g.drawString(text, 10, textY);
        } else {
            g.drawString("Score: " + score, leftOffset + 10, textY);
            String timeText = "Time: " + formatElapsedTime();
            int textWidth = g.getFontMetrics().stringWidth(timeText);
            g.drawString(timeText, getWidth() - textWidth - 10, textY);
        }
    }


    /**
     * A Swing Timer által rendszeresen  meghívott eseménykezelő.
     * Ez felelős a játékciklus frissítéséért és a képernyő újrarajzolásáért.
     *
     * @param e Az esemény objektum.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    /**
     * Frissíti a játék logikai állapotát.
     *
     * Feladatai:
     *
     * Ellenőrzi a szupererő (PowerUp) időzítőjét, és ha lejárt, visszaállítja a szellemeket.
     * Mozgatja Pacmant és ellenőrzi a pellet vagy cseresznye evést.
     * Ha cseresznyét eszünk, aktiválja a szupererőt.
     * Mozgatja a szellemeket és ellenőrzi az ütközéseket.
     * Kezeli a speciális ütközést: ha a szellem ijedt, akkor Pacman megeszi, egyébként Pacman életet veszít.
     *
     */
    private void updateGame() {
        if (sessionEnded) return;

        if (powerUpEndTime > 0 && System.currentTimeMillis() > powerUpEndTime) {
            powerUpEndTime = 0;
            for (Ghost gh : ghosts) {
                gh.setFrightened(false);
            }
        }

        pacman.update(map, null);

        if (map.consumePellet(pacman.getX(), pacman.getY(), pacman.getSize())) {
            score += PELLET_SCORE;
            if (!map.hasRemainingPellets()) {
                finishSession(true);
                return;
            }
        }

        if (map.consumeCherry(pacman.getX(), pacman.getY(), pacman.getSize())) {
            score += CHERRY_SCORE;
            activatePowerUp();
        }

        for (Ghost gh : ghosts) {
            gh.update(map, pacman);

            if (!sessionEnded && collides(pacman, gh)) {
                if (gh.isFrightened()) {
                    score += GHOST_EAT_SCORE;
                    gh.reset();

                    if (powerUpEndTime > 0 && System.currentTimeMillis() < powerUpEndTime) {
                        gh.setFrightened(true);
                    }

                } else {
                    handleLifeLost();
                    break;
                }
            }
        }
    }


    /**
     * Ellenőrzi, hogy két entitás (pl. Pacman és egy szellem) ütközik-e.
     *
     * @param a Az egyik entitás.
     * @param b A másik entitás.
     * @return Igaz, ha a két entitás befoglaló téglalapja metszi egymást, egyébként hamis.
     */
    private boolean collides(Entity a, Entity b) {
        return a.getBounds().intersects(b.getBounds());
    }

    /**
     * Kezeli azt az eseményt, amikor Pacman ütközik egy szellemmel.
     * Csökkenti az életek számát, és visszaállítja a szereplőket a kezdőpozícióba,
     * vagy leállítja a játékot, ha elfogytak az életek.
     */
    private void handleLifeLost() {
        lives--;
        if (lives <= 0) {
            finishSession(false);
        } else {
            pacman.reset();
            for (Ghost gh : ghosts) {
                gh.reset();
            }
            pauseMovementTimer();
        }
    }

    /**
     * Elindítja a játékidő mérését, ha a játékos megmozdul.
     */
    private void startMovementTimer() {
        if (!movementTimerRunning && !sessionEnded) {
            movementTimerRunning = true;
            movementTimerStart = System.currentTimeMillis();
        }
    }

    /**
     * Szünetelteti a játékidő mérését, és hozzáadja az aktuális szakasz idejét az összesített időhöz.
     */
    private void pauseMovementTimer() {
        if (movementTimerRunning) {
            elapsedMillis += System.currentTimeMillis() - movementTimerStart;
            movementTimerRunning = false;
        }
    }

    /**
     * Formázza az eltelt időt "PERC:MÁSODPERC.EZRED" formátumba.
     *
     * @return A formázott idő szövegesen.
     */
    private String formatElapsedTime() {
        long total = elapsedMillis;
        if (movementTimerRunning) {
            total += System.currentTimeMillis() - movementTimerStart;
        }
        long minutes = total / 60000;
        long seconds = (total / 1000) % 60;
        long centiseconds = (total / 10) % 100;
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds);
    }

    /**
     * Belső osztály a billentyűzetes vezérlés kezelésére.
     */
    private class KeyHandler extends KeyAdapter {

        /**
         * Akkor hívódik meg, ha a felhasználó lenyom egy billentyűt.
         *
         * @param e A billentyűesemény.
         */

        @Override
        public void keyPressed(KeyEvent e) {
            if (sessionEnded) {
                return;
            }

            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                handlePause();
                return;
            }

            if (isMovementKey(e.getKeyCode())) {
                startMovementTimer();
            }
            pacman.keyPressed(e);
        }
    }

    /**
     * Ellenőrzi, hogy a lenyomott billentyű mozgásirányító gomb-e (WASD vagy Nyilak).
     *
     * @param keyCode A billentyű kódja.
     * @return Igaz, ha mozgásbillentyű, egyébként hamis.
     */
    private boolean isMovementKey(int keyCode) {
        return keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_A
                || keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_D
                || keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN
                || keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT;
    }

    /**
     * Lezárja a jelenlegi játékmenetet (győzelem vagy vereség esetén).
     *
     * @param victory Igaz, ha a játékos nyert, hamis, ha vesztett.
     */
    private void finishSession(boolean victory) {
        if (sessionEnded) {
            return;
        }
        sessionEnded = true;
        this.victory = victory;
        pauseMovementTimer();
        timer.stop();
        if (victory) {
            listener.onGameWon(difficulty, playerName, getElapsedTime());
        } else {
            listener.onGameOver(difficulty, playerName);
        }
    }

    /**
     * Kiszámolja a teljes eltelt játékidőt.
     *
     * @return Az eltelt idő milliszekundumban.
     */
    private long getElapsedTime() {
        long total = elapsedMillis;
        if (movementTimerRunning) {
            total += System.currentTimeMillis() - movementTimerStart;
        }
        return total;
    }

    /**
     * Kezeli a játék szüneteltetését (ESC gomb).
     * Megállítja a játékot, és feldob egy választóablakot (Folytatás vagy Mentés).
     */
    private void handlePause() {
        timer.stop();
        pauseMovementTimer();

        Object[] options = {"Resume", "Save and Exit"};
        int choice = JOptionPane.showOptionDialog(this,
                "Game is paused. What would you like to do?",
                "Pause",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 1) {
            saveAndExit();
        } else {
            timer.start();
            if (movementTimerRunning) {
                movementTimerStart = System.currentTimeMillis();
            }
        }
    }

    /**
     * Aktiválja a szupererőt (PowerUp).
     *
     * Beállítja az időzítő lejáratát (jelenlegi idő + 10 másodperc),
     * és minden szellemet ijedt állapotba helyez.
     */
    private void activatePowerUp() {
        powerUpEndTime = System.currentTimeMillis() + POWERUP_D;
        for (Ghost gh : ghosts) {
            gh.setFrightened(true);
        }
    }

    /**
     * Összegyűjti az aktuális játékállapotot, elmenti fájlba a SaveManager segítségével,
     * majd visszalép a főmenübe.
     */
    private void saveAndExit() {
        GameState state = new GameState();
        state.score = this.score;
        state.lives = this.lives;
        state.elapsedTime = getElapsedTime();
        state.pacmanX = pacman.getX();
        state.pacmanY = pacman.getY();
        state.difficulty = this.difficulty;

        state.pellets = map.getPelletStates();
        state.cherries = map.getCherryStates();
        state.ghostPositions = new java.util.ArrayList<>();
        for (Ghost g : ghosts) {
            state.ghostPositions.add(new Point(g.getX(), g.getY()));
        }

        SaveManager.saveGame(difficulty, state);
        listener.onExitToMenu();
    }
}

