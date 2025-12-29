package vargatamas.pacman.view;

import vargatamas.pacman.model.Difficulty;
import vargatamas.pacman.model.HighScoreManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A főmenü (Start Menu) grafikus panelje.
 *
 * Ez az osztály felelős a játék indítóképernyőjének megjelenítéséért.
 * Tartalmazza a játékosnév megadására szolgáló mezőt, a nehézségi szint választó gombokat,
 * valamint a toplistákat megjelenítő táblázatokat.
 */
public class StartMenuPanel extends JPanel {

    /**
     * Interfész a StartMenuPanel és anGameFrame közötti kommunikációhoz.
     * A menü ezen keresztül jelzi, ha a felhasználó elindította a játékot.
     */
    public interface Listener {
        /**
         * Akkor hívódik meg, ha a felhasználó rákattint valamelyik nehézségi szint gombjára.
         *
         * @param difficulty A választott nehézségi szint.
         * @param playerName A megadott játékosnév.
         */
        void onStartGame(Difficulty difficulty, String playerName);
    }

    private final Listener listener;
    private final HighScoreManager highScoreManager;
    private final JTextField nameField = new JTextField(15);
    private final Map<Difficulty, JTable> leaderboardTables = new EnumMap<>(Difficulty.class);
    private final Dimension boardSize;
    private final Image backgroundImage;
    private final Color CARD_BACKGROUND = new Color(255, 255, 255, 220);
    private final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 16);
    private final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 20);

    /**
     * Konstruktor: Inicializálja a menü panelt.
     *
     * @param listener         A GameFrame implementációja, amely kezeli a játék indítását.
     * @param highScoreManager A toplista adatokat kezelő objektum.
     * @param boardSize        A panel kívánt mérete.
     */
    public StartMenuPanel(Listener listener, HighScoreManager highScoreManager, Dimension boardSize) {
        this.listener = listener;
        this.highScoreManager = highScoreManager;
        this.boardSize = new Dimension(boardSize);
        this.backgroundImage = new ImageIcon(getClass().getResource("/pixelart/ua.png")).getImage();
        setPreferredSize(this.boardSize);
        setOpaque(false);
        buildUi();
    }

    /**
     * Felépíti a grafikus felhasználói felületet (GUI).
     *
     * Három fő részre osztja a képernyőt (bal, közép, jobb) egy GridLayout segítségével.
     */
    private void buildUi() {
        setLayout(new GridLayout(1, 3, 40, 0));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        add(buildLeftPanel());
        add(buildCenterPanel());
        add(buildRightPanel());
    }

    /**
     * Létrehozza a bal oldali panelt, amely a játékosnév megadását tartalmazza.
     *
     * @return A felépített bal oldali komponens.
     */
    private JComponent buildLeftPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);
        RoundedPanel card = new RoundedPanel(30);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        card.setBackground(CARD_BACKGROUND);
        JLabel titleLabel = new JLabel("User Name");
        titleLabel.setFont(HEADING_FONT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ImageIcon rawIcon = new ImageIcon(getClass().getResource("/pixelart/usericon.png"));
        Image scaledImage = rawIcon.getImage().getScaledInstance(64, 64, Image.SCALE_DEFAULT);
        JLabel iconLabel = new JLabel(new ImageIcon(scaledImage));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(nameField);
        container.add(card);
        return container;
    }

    /**
     * Létrehozza a középső panelt, amely a nehézségi szint választó gombokat tartalmazza.
     *
     * @return A felépített középső komponens.
     */
    private JComponent buildCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 30));
        panel.setOpaque(false);

        for (Difficulty difficulty : Difficulty.values()) {
            JButton button = createStyledButton(difficulty);
            panel.add(button);
        }
        return panel;
    }

    /**
     * Létrehozza a jobb oldali panelt, amely a toplistákat jeleníti meg.
     *
     * @return A felépített jobb oldali komponens.
     */
    private JComponent buildRightPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Box.createVerticalStrut(100));

        for (Difficulty diff : Difficulty.values()) {
            JTable table = createLeaderboardTable();
            leaderboardTables.put(diff, table);
            RoundedPanel card = new RoundedPanel(20);
            card.setLayout(new BorderLayout());
            card.setBackground(CARD_BACKGROUND);
            card.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            JLabel header = new JLabel(diff.getDisplayName() + " Top 3", SwingConstants.CENTER);
            header.setFont(HEADING_FONT);
            header.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
            card.add(header, BorderLayout.NORTH);
            card.add(table, BorderLayout.CENTER);
            card.setMaximumSize(new Dimension(400, 130));
            card.setPreferredSize(new Dimension(380, 130));
            panel.add(card);
            panel.add(Box.createVerticalStrut(20));
        }

        refreshLeaderboards();
        return panel;
    }

    /**
     * Létrehoz egy egyedi stílusú, lekerekített sarkú gombot a megadott nehézségi szinthez.
     *
     * @param difficulty A gombhoz tartozó nehézségi szint.
     * @return A létrehozott JButton.
     */
    private JButton createStyledButton(Difficulty difficulty) {
        JButton button = new JButton(difficulty.getDisplayName()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(new Color(200, 200, 200));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(240, 240, 240));
                } else {
                    g2.setColor(CARD_BACKGROUND);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g2);
                g2.dispose();
            }
        };

        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> handleStart(difficulty));
        return button;
    }

    /**
     * Létrehoz és feltölt egy JTable komponenst a toplista megjelenítéséhez.
     *
     * @return A beállított JTable objektum.
     */
    private JTable createLeaderboardTable() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"#", "Név", "Idő"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setShowGrid(false);
        table.setOpaque(false);
        ((DefaultTableCellRenderer)table.getDefaultRenderer(Object.class)).setOpaque(false);
        table.setBackground(new Color(0,0,0,0));
        table.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JTableHeader header = table.getTableHeader();
        header.setOpaque(false);
        header.setBackground(new Color(0,0,0,0));
        header.setFont(table.getFont().deriveFont(Font.BOLD));
        table.getColumnModel().getColumn(0).setPreferredWidth(25);
        table.getColumnModel().getColumn(0).setMaxWidth(25);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setMinWidth(80);

        return table;
    }

    /**
     * Kezeli a játék indítását.
     * <
     * Ellenőrzi, hogy a felhasználó adott-e meg nevet. Ha igen, értesíti a listenert.
     * Ha nem, hibaüzenetet jelenít meg.
     *
     * @param difficulty A kiválasztott nehézségi szint.
     */
    private void handleStart(Difficulty difficulty) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name on the left!", "Missing Name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        listener.onStartGame(difficulty, name);
    }

    /**
     * Frissíti a toplista táblázatok tartalmát a legfrissebb adatokkal.
     * Ezt a metódust hívja meg a GameFrame, amikor visszatérünk a menübe.
     */
    public void refreshLeaderboards() {
        for (Difficulty diff : Difficulty.values()) {
            JTable table = leaderboardTables.get(diff);
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            List<HighScoreManager.ScoreEntry> entries = highScoreManager.getTopScores(diff);
            for (int i = 0; i < entries.size(); i++) {
                HighScoreManager.ScoreEntry entry = entries.get(i);
                model.addRow(new Object[]{(i + 1) + ".", entry.name, entry.formattedTime()});
            }
            while (model.getRowCount() < 3) {
                model.addRow(new Object[]{"-", "-", "-"});
            }
        }
    }

    /**
     * Felülírja a JPanel kirajzoló metódusát a háttérkép megjelenítéséhez.
     *
     * @param g A grafikus kontextus.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    /**
     * Belső osztály lekerekített sarkú panelek létrehozásához.
     */
    class RoundedPanel extends JPanel {
        private int radius;

        /**
         * Konstruktor: Létrehoz egy lekerekített panelt a megadott sugárral.
         *
         * @param radius A lekerekítés sugara pixelben.
         */
        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        /**
         * Kirajzolja a panel hátterét lekerekített téglalapként.
         *
         * @param g A grafikus kontextus.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }
    }
}