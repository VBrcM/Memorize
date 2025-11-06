import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class GamePanel extends JPanel implements Card.CardClickListener { // *** CHANGE: implements CardClickListener ***

    private final Controller controller;

    // Card Emojis
    private final String[] ALL_CARD_VALUES = {
            "🐶", "🐱", "🐭", "🐹", "🐻", "🐼", "🦊", "🐰", "🍎", "🍊",
            "🍋", "🍉", "🍇", "🍓", "🍍", "🥝", "⚽", "🏀", "🏈", "⚾",
            "🎾", "🏐", "🎱", "🏓", "🚗", "🚕", "🚌", "🚒", "🚑", "🚓",
            "🚚", "🚛", "🚀", "🛰️", "🛸", "🚨", "🚲", "🛵", "🏍️", "🛴",
            "🚂", "🚆", "🚇", "🚝", "🚋", "🚃", "⚓", "⛵", "🚤", "⛴️"
    };

    // UI Components
    private JPanel gridPanel;
    private JLabel timerLabel;

    // Game State Variables
    private int currentRowCount;
    private int currentColCount;
    private Card[][] cardGrid;
    private List<Card> flippedCards;
    private int matchesFound;
    private boolean gameActive;
    private boolean memorizingPhase;
    private Timer gameTimer;
    private int currentTimeRemaining;

    // Colors
    private static final Color DARK_NIGHT_BLUE = new Color(26, 44, 74);
    private static final Color BRIGHT_WHITE = new Color(236, 242, 255);
    private static final Color HOVER_BLUE = new Color(42, 74, 122);


    public GamePanel(Controller controller) {
        this.controller = controller;
        this.flippedCards = new ArrayList<>();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        setBackground(DARK_NIGHT_BLUE);

        setupUI();
        setupTimer();

        gameActive = false;
        currentTimeRemaining = 0;
        memorizingPhase = false;
    }

    private void setupUI() {
        // Status Panel (Timer)
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        statusPanel.setBackground(DARK_NIGHT_BLUE);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        timerLabel = new JLabel("Time: 00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        timerLabel.setForeground(BRIGHT_WHITE);

        statusPanel.add(timerLabel);
        add(statusPanel, BorderLayout.NORTH);

        // Game Grid Container
        gridPanel = new JPanel();
        gridPanel.setBackground(DARK_NIGHT_BLUE);
        gridPanel.setBorder(BorderFactory.createLineBorder(HOVER_BLUE, 2));
        add(gridPanel, BorderLayout.CENTER);
    }

    // Timer setup
    private void setupTimer() {
        gameTimer = new Timer(1000, e -> {
            if (gameActive) {
                currentTimeRemaining--;
                updateTimerDisplay();

                if (currentTimeRemaining <= 0) {
                    gameActive = false;
                    gameTimer.stop();
                    controller.gameOver("Time's up! You ran out of time.", "Game Over", JOptionPane.ERROR_MESSAGE);
                    setAllCardsEnabled(false);
                }
            }
        });
        gameTimer.setInitialDelay(0);
        // Removed gameTimer.start()
    }

    // Initialize Game
    public void initializeGame(int rows, int cols, int timeLimit) {
        this.currentRowCount = rows;
        this.currentColCount = cols;
        this.currentTimeRemaining = timeLimit;

        // Reset state
        matchesFound = 0;
        gameActive = false;
        flippedCards.clear();
        updateTimerDisplay();

        gameTimer.stop(); // Stop any running timer from a previous game

        int totalCells = rows * cols;
        int uniquePairs = totalCells / 2;

        List<String> values = new ArrayList<>();
        // Get the cards needed
        String[] cardsToUse = Arrays.copyOfRange(ALL_CARD_VALUES, 0, Math.min(uniquePairs, ALL_CARD_VALUES.length));

        for (String card : cardsToUse) {
            values.add(card);
            values.add(card);
        }
        Collections.shuffle(values);

        // Build the grid UI
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(currentRowCount, currentColCount, 8, 8));
        cardGrid = new Card[currentRowCount][currentColCount];

        int k = 0;
        for (int i = 0; i < currentRowCount; i++) {
            for (int j = 0; j < currentColCount; j++) {
                // *** CHANGE: Pass 'this' as the CardClickListener ***
                Card card = new Card(values.get(k++), this);
                cardGrid[i][j] = card;

                // *** REMOVED: card.addActionListener(this) ***

                gridPanel.add(card);

                // Flip card face-up for memorization
                card.flip();
            }
        }

        gridPanel.revalidate();
        gridPanel.repaint();

        // Start Memorization Phase (3 second delay)
        setAllCardsEnabled(false);
        this.memorizingPhase = true;

        Timer memorizationTimer = new Timer(3000, e -> {
            startMatchPhase();
            ((Timer)e.getSource()).stop();
        });
        memorizationTimer.setRepeats(false);
        memorizationTimer.start();
    }

    /** Ends memorization, flips cards down, enables interaction. */
    private void startMatchPhase() {
        // Flip all cards back down
        for (int i = 0; i < currentRowCount; i++) {
            for (int j = 0; j < currentColCount; j++) {
                cardGrid[i][j].unflip();
            }
        }

        // Allow clicks
        setAllCardsEnabled(true);
        this.memorizingPhase = false;
        updateTimerDisplay();

        gameActive = true;
        gameTimer.start(); // Start the timer now that the match phase begins!
    }

    // Updates timer display
    private void updateTimerDisplay() {
        int minutes = currentTimeRemaining / 60;
        int seconds = currentTimeRemaining % 60;
        String timeString = String.format("Time: %02d:%02d", minutes, seconds);
        timerLabel.setText(timeString);

        // Low time color change
        if (currentTimeRemaining <= 10) {
            timerLabel.setForeground(new Color(255, 99, 71));
        } else {
            timerLabel.setForeground(BRIGHT_WHITE);
        }
    }

    // *** NEW: Implementation of the Card.CardClickListener interface ***
    @Override
    public void cardClicked(Card clickedCard) {
        handleCardFlip(clickedCard);
    }

    // Click on card logic (called by cardClicked)
    private void handleCardFlip(Card clickedCard) {
        if (memorizingPhase || !gameActive) return; // Add check for gameActive

        if (clickedCard.isFlipped() || clickedCard.isMatched() || flippedCards.size() >= 2) {
            return;
        }

        clickedCard.flip();
        flippedCards.add(clickedCard);

        if (flippedCards.size() == 2) {
            setAllCardsEnabled(false);

            // Delay before checking match
            Timer delayTimer = new Timer(500, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    checkForMatch();
                    ((Timer)e.getSource()).stop();
                }
            });
            delayTimer.setRepeats(false);
            delayTimer.start();
        }
    }

    // Compare for match
    private void checkForMatch() {
        Card card1 = flippedCards.get(0);
        Card card2 = flippedCards.get(1);

        if (card1.getCardValue().equals(card2.getCardValue())) {
            // Match Found
            card1.setMatched(true);
            card2.setMatched(true);
            matchesFound++;

            // Check for win
            if (matchesFound == (currentRowCount * currentColCount) / 2) {
                gameActive = false;
                gameTimer.stop();

                String timeRemainingSeconds = String.valueOf(currentTimeRemaining);

                controller.gameOver(
                        "You found all the matches with " + timeRemainingSeconds + " seconds left!",
                        "Congratulations!",
                        JOptionPane.INFORMATION_MESSAGE
                );
                setAllCardsEnabled(false);
            }
        } else {
            // No Match
            card1.unflip();
            card2.unflip();
        }

        flippedCards.clear();
        if (matchesFound < (currentRowCount * currentColCount) / 2) {
            setAllCardsEnabled(true);
        }
    }

    // Enable/disable all non-matched cards
    private void setAllCardsEnabled(boolean enabled) {
        for (int i = 0; i < currentRowCount; i++) {
            for (int j = 0; j < currentColCount; j++) {
                if (cardGrid[i] != null && cardGrid[i][j] != null && !cardGrid[i][j].isMatched()) {
                    cardGrid[i][j].setEnabled(enabled);
                }
            }
        }
    }

    // *** REMOVED: public void actionPerformed(ActionEvent e) {} ***
}