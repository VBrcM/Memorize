import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Menu panel for difficulty selection. */
public class Menu extends JPanel implements ActionListener {

    private final Controller controller;
    private static final int MAX_DIMENSION = 10;
    private static final int CUSTOM_DEFAULT_TIME = 90;

    public Menu(Controller controller) {
        this.controller = controller;
        setupUI();
    }

    private void setupUI() {
        // Main setup
        setLayout(new BorderLayout(0, 30));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        setBackground(new Color(16, 28, 51));
        setPreferredSize(new Dimension(850, 850));

        // Title Panel
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(new Color(16, 28, 51));

        JLabel title = new JLabel("Memorize", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(new Color(236, 242, 255));

        JLabel subtitle = new JLabel("Select Difficulty to Start", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(new Color(191, 206, 220));

        titlePanel.add(title);
        titlePanel.add(subtitle);
        add(titlePanel, BorderLayout.NORTH);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(new Color(16, 28, 51));

        Font buttonFont = new Font("Arial", Font.BOLD, 18);

        // Button Colors
        Color difficultyColor = new Color(95, 141, 191);
        Color customColor = new Color(236, 242, 255);
        Color customTextColor = new Color(26, 44, 74);
        Color exitColor = new Color(42, 74, 122);

        // Buttons
        JButton easyButton = createMenuButton("Easy", buttonFont, difficultyColor, Color.WHITE);
        easyButton.setActionCommand("Easy");

        JButton normalButton = createMenuButton("Normal", buttonFont, difficultyColor, Color.WHITE);
        normalButton.setActionCommand("Normal");

        JButton hardButton = createMenuButton("Hard", buttonFont, difficultyColor, Color.WHITE);
        hardButton.setActionCommand("Hard");

        JButton customButton = createMenuButton("Custom...", buttonFont, customColor, customTextColor);
        customButton.setActionCommand("Custom");

        JButton exitButton = createMenuButton("Exit", buttonFont, exitColor, Color.WHITE);
        exitButton.setActionCommand("Exit");


        // Add buttons
        buttonPanel.add(easyButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(normalButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(hardButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(customButton);
        buttonPanel.add(Box.createVerticalStrut(30));
        buttonPanel.add(exitButton);

        add(buttonPanel, BorderLayout.CENTER);
    }


    private JButton createMenuButton(String text, Font font, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        // Fixed button size
        button.setMaximumSize(new Dimension(200, 50));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.addActionListener(this);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    // Helper for white text
    private JButton createMenuButton(String text, Font font, Color bgColor) {
        return createMenuButton(text, font, bgColor, Color.WHITE);
    }

    // Action Listener
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("Easy")) {
            controller.startGame(4, 4, 60);

        } else if (command.equals("Normal")) {
            controller.startGame(6, 6, 45);

        } else if (command.equals("Hard")) {
            controller.startGame(8, 8, 30);

        } else if (command.equals("Custom")) {
            handleCustomDifficulty();
        } else if (command.equals("Exit")) {
            System.exit(0);
        }
    }

    /** Prompts for custom difficulty. */
    private void handleCustomDifficulty() {
        try {
            // Get rows input
            String inputRows = JOptionPane.showInputDialog(this, "Enter number of Rows (4 to " + MAX_DIMENSION + "):", 4);
            if (inputRows == null) return;
            int rows = Math.min(MAX_DIMENSION, Math.max(4, Integer.parseInt(inputRows)));

            // Get columns input
            String inputCols = JOptionPane.showInputDialog(this, "Enter number of Columns (4 to " + MAX_DIMENSION + "):", 4);
            if (inputCols == null) return;
            int cols = Math.min(MAX_DIMENSION, Math.max(4, Integer.parseInt(inputCols)));

            // Check for even cell count
            if (rows * cols % 2 != 0) {
                JOptionPane.showMessageDialog(this, "Custom board size must result in an even number of cells.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get time limit input
            String inputTime = JOptionPane.showInputDialog(this, "Enter Time Limit in seconds (Minimum 30s):", CUSTOM_DEFAULT_TIME);
            if (inputTime == null) return;
            int timeLimit = Math.max(30, Integer.parseInt(inputTime));

            controller.startGame(rows, cols, timeLimit);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. Please enter valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}