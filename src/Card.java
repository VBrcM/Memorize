import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Card extends JPanel {

    private final String cardValue;
    private final CardClickListener clickListener;

    private JLabel faceLabel;
    private boolean isFlipped = false;
    private boolean isMatched = false;

    // Constants (replicated from Memorize.java for consistency)
    private static final Color DARK_NIGHT_BLUE = new Color(26, 44, 74);
    private static final Color BRIGHT_WHITE = new Color(236, 242, 255);
    private static final Color HOVER_BLUE = new Color(42, 74, 122);

    // Interface for GamePanel to listen to clicks
    public interface CardClickListener {
        void cardClicked(Card card);
    }

    public Card(String value, CardClickListener listener) {
        this.cardValue = value;
        this.clickListener = listener;

        // Panel setup
        setPreferredSize(new Dimension(80, 80));
        setOpaque(true);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(HOVER_BLUE, 2));

        // Label for the card value
        faceLabel = new JLabel(cardValue, SwingConstants.CENTER);
        faceLabel.setFont(new Font(Font.DIALOG, Font.BOLD, 40));

        faceLabel.setForeground(BRIGHT_WHITE);
        faceLabel.setVisible(false); // Hidden by default
        add(faceLabel, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled() && !isMatched) {
                    clickListener.cardClicked(Card.this);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled() && !isFlipped) setBackground(HOVER_BLUE.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled() && !isFlipped) setBackground(DARK_NIGHT_BLUE.brighter());
            }
        });

        unflip(); // Set initial closed state colors
    }

    public void flip() {
        this.isFlipped = true;
        this.faceLabel.setVisible(true);
        setBackground(BRIGHT_WHITE);
        this.faceLabel.setForeground(DARK_NIGHT_BLUE);
    }

    public void unflip() {
        this.isFlipped = false;
        this.faceLabel.setVisible(false);
        setBackground(DARK_NIGHT_BLUE.brighter());
        this.faceLabel.setForeground(BRIGHT_WHITE);
    }

    public void setMatched(boolean matched) {
        this.isMatched = matched;
        if (matched) {
            setBackground(new Color(60, 179, 113)); // Medium Sea Green for match
            this.setEnabled(false); // Disable interaction
        }
    }

    public boolean isFlipped() { return isFlipped; }
    public boolean isMatched() { return isMatched; }
    public String getCardValue() { return cardValue; }
}