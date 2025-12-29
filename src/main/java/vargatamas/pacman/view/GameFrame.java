package vargatamas.pacman.view;
import vargatamas.pacman.model.Difficulty;
import vargatamas.pacman.model.HighScoreManager;
import vargatamas.pacman.model.MapLoader;
import vargatamas.pacman.controller.GamePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * A játék főablaka (Main Window).
 *
 * Ez az osztály felelős a teljes alkalmazás grafikus keretéért.
 *  CardLayout-ot használ a különböző nézetek (Főmenü és Játék) közötti váltáshoz.
 * Implementálja a panelek interfészeit, így központi vezérlőként működik
 * a menü és a játékmenet között.
 */
public class GameFrame extends JFrame implements StartMenuPanel.Listener, GamePanel.GameListener {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final HighScoreManager highScoreManager = new HighScoreManager();
    private final Dimension boardSize;
    private final StartMenuPanel menuPanel;
    private GamePanel currentGamePanel;

    /**
     * Konstruktor: Inicializálja a főablakot.
     *
     * Kiszámolja a szükséges ablakméretet, létrehozza a menüsort,
     * inicializálja a kártyás elrendezést, és alapértelmezetten a főmenüt jeleníti meg.
     */
    public GameFrame() {
        boardSize = computeBoardSize();

        setJMenuBar(createMenuBar());

        menuPanel = new StartMenuPanel(this, highScoreManager, boardSize);
        cardPanel.setPreferredSize(boardSize);
        cardPanel.add(menuPanel, "menu");

        setContentPane(cardPanel);
        setTitle("Pacman");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        showMenu();
        setVisible(true);
    }

    /**
     * Létrehozza az ablak felső menüsorát.
     * <
     * Jelenleg egy "Menu" fület tartalmaz, benne a "Leaderboard mentése JSON-be" opcióval,
     * amely lehetővé teszi a toplista manuális exportálását.
     *
     * @return A felépített JMenuBar objektum.
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Menu");

        JMenuItem exportItem = new JMenuItem("Save Leaderboard to JSON");

        exportItem.addActionListener((ActionEvent e) -> {
            highScoreManager.exportLeaderboardToJson();

            JOptionPane.showMessageDialog(this,
                    "Leaderboard successfully saved to 'leaderboard_export.json' file!",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        fileMenu.add(exportItem);
        menuBar.add(fileMenu);

        return menuBar;
    }


    /**
     * Megjeleníti a főmenüt és eltávolítja az éppen futó játékot.
     *
     * Ez a metódus gondoskodik arról, hogy a korábbi játékpéldány törlődjön a memóriából,
     * és frissíti a toplistát a menüben, mielőtt megjelenítené azt.
     */
    private void showMenu() {
        if (currentGamePanel != null) {
            cardPanel.remove(currentGamePanel);
            currentGamePanel = null;
        }
        cardPanel.setPreferredSize(boardSize);
        menuPanel.refreshLeaderboards();
        cardLayout.show(cardPanel, "menu");
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Elindít egy új játékot a kiválasztott nehézségi szinten.
     *
     * Ezt a metódust a  StartMenuPanel hívja meg az interfészen keresztül.
     * Létrehoz egy új  GamePanel példányt, hozzáadja a kártyákhoz, és átvált rá.
     *
     * @param difficulty A kiválasztott nehézségi szint.
     * @param playerName A játékos neve.
     */
    @Override
    public void onStartGame(Difficulty difficulty, String playerName) {
        currentGamePanel = new GamePanel(difficulty, playerName, this);
        cardPanel.add(currentGamePanel, "game");
        cardLayout.show(cardPanel, "game");
        cardPanel.setPreferredSize(new Dimension(currentGamePanel.getPreferredSize()));
        pack();
        setLocationRelativeTo(null);
        currentGamePanel.requestFocusInWindow();
    }

    /**
     * Kezeli a játék megnyerésének eseményét.
     *
     * Elmenti az eredményt a toplistába, majd megjelenít egy dialógusablakot,
     * ahol a játékos választhat a főmenübe lépés vagy a kilépés között.
     *
     * @param difficulty    A teljesített nehézségi szint.
     * @param playerName    A játékos neve.
     * @param elapsedMillis Az elért időeredmény.
     */
    @Override
    public void onGameWon(Difficulty difficulty, String playerName, long elapsedMillis) {
        highScoreManager.recordScore(difficulty, playerName, elapsedMillis);

        Object[] options = {"Main Menu", "Exit"};
        int choice = JOptionPane.showOptionDialog(this,
                playerName + " has completed the " + difficulty.getDisplayName() + " level!\n" +
                        "Time: " + formatTime(elapsedMillis) + "\n\n" +
                        "What would you like to do?",
                "Congratulations!",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 1) {
            System.exit(0);
        } else {
            showMenu();
        }
    }

    /**
     * Kezeli a játék elvesztésének eseményét (Game Over).
     *
     * Megjelenít egy dialógusablakot a vereségről, ahol a játékos választhat
     * a főmenübe lépés vagy a kilépés között. Nem ment pontszámot.
     *
     * @param difficulty A játszott nehézségi szint.
     * @param playerName A játékos neve.
     */
    @Override
    public void onGameOver(Difficulty difficulty, String playerName) {
        Object[] options = {"Main Menu", "Exit"};
        int choice = JOptionPane.showOptionDialog(this,
                playerName + " has lost all lives on the " + difficulty.getDisplayName() + " level.\n\n" +
                        "What would you like to do?",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 1) {
            System.exit(0);
        } else {
            showMenu();
        }
    }

    /**
     * Kezeli a játékból való kilépést (ESC menüből).
     *
     * Visszavált a főmenü nézetre.
     */
    @Override
    public void onExitToMenu() {
        showMenu();
    }

    /**
     * Segédmetódus az idő formázására (milliszekundum -> perc:másodperc.század).
     *
     * @param millis Az idő milliszekundumban.
     * @return Formázott időstring.
     */
    private String formatTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis / 1000) % 60;
        long centiseconds = (millis / 10) % 100;
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds);
    }

    /**
     * Kiszámolja a szükséges ablakméretet az "Easy" pálya méretei alapján.
     * Ez biztosítja, hogy az ablak akkora legyen, hogy a pálya pontosan elférjen benne.
     *
     * @return A kiszámolt dimenzió (szélesség, magasság).
     */
    private Dimension computeBoardSize() {
        MapLoader loader = new MapLoader(Difficulty.EASY.getMapPath());
        return new Dimension(loader.getBoardWidth(), loader.getBoardHeight());
    }
}