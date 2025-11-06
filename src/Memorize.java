import javax.swing.*;
import java.awt.*;

public class Memorize extends JFrame implements Controller {

    private static final String MENU_VIEW = "MenuScreen";
    private static final String GAME_VIEW = "GameScreen";

    private CardLayout cardLayout;
    private JPanel mainContainer;

    private Menu menuPanel;
    private GamePanel gamePanel;

    private int lastRows = 4;
    private int lastCols = 4;
    private int lastTimeLimit = 60;

    private static final Color DARK_NIGHT_BLUE = new Color(26, 44, 74);
    private static final Color BRIGHT_WHITE = new Color(236, 242, 255);
    private static final Color HOVER_BLUE = new Color(42, 74, 122);

    public Memorize() {
        // Apply colors to JMenuBar globally
        UIManager.put("MenuBar.background", DARK_NIGHT_BLUE);
        UIManager.put("MenuBar.foreground", BRIGHT_WHITE);
        UIManager.put("Menu.background", DARK_NIGHT_BLUE);
        UIManager.put("Menu.foreground", BRIGHT_WHITE);
        UIManager.put("MenuItem.background", DARK_NIGHT_BLUE);
        UIManager.put("MenuItem.foreground", BRIGHT_WHITE);
        UIManager.put("MenuItem.selectionBackground", HOVER_BLUE);
        UIManager.put("MenuItem.selectionForeground", BRIGHT_WHITE);

        setTitle("Concentration Match Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setupMenuBar();

        // Initialize main container
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Initialize panels and add to container
        menuPanel = new Menu(this);
        gamePanel = new GamePanel(this);

        mainContainer.add(menuPanel, MENU_VIEW);
        mainContainer.add(gamePanel, GAME_VIEW);

        add(mainContainer);

        showMenu();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Game Menu and items
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game (Back to Menu)");
        newGameItem.addActionListener(e -> showMenu());
        gameMenu.add(newGameItem);
        gameMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        // Info Menu and item
        JMenu infoMenu = new JMenu("Info");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutInfo());
        infoMenu.add(aboutItem);

        menuBar.add(gameMenu);
        menuBar.add(infoMenu);
        setJMenuBar(menuBar);
    }

    private void showAboutInfo() {
        String message = "Creator: Bobe Rowyn Chris M. Vallejos\n"
                + "Project: CSS123P Project";
        JOptionPane.showMessageDialog(this, message, "About Concentration Match Game", JOptionPane.INFORMATION_MESSAGE);
    }

    // Controller methods

    @Override
    public void startGame(int rows, int cols, int timeLimit) {
        // Save parameters and switch to game view
        this.lastRows = rows;
        this.lastCols = cols;
        this.lastTimeLimit = timeLimit;

        // FIX 1: UNCOMMENTED THE INITIALIZE GAME CALL
        gamePanel.initializeGame(rows, cols, timeLimit);

        cardLayout.show(mainContainer, GAME_VIEW);
        pack();
    }

    @Override
    public void showMenu() {
        cardLayout.show(mainContainer, MENU_VIEW);
        pack();
    }

    @Override
    public void gameOver(String message, String title, int messageType) {
        // Dialog and button handling
        Object[] options = {"Play Again", "New Game", "Exit to Menu"};

        int choice = JOptionPane.showOptionDialog(
                this,
                message + "\n\nWhat would you like to do next?",
                title,
                JOptionPane.DEFAULT_OPTION,
                messageType,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            startGame(this.lastRows, this.lastCols, this.lastTimeLimit);
        } else if (choice == 1 || choice == 2 || choice == JOptionPane.CLOSED_OPTION) {
            showMenu();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Memorize::new);
    }
}