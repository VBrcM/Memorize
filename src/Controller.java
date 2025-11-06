import javax.swing.JOptionPane;

public interface Controller {
    void startGame(int rows, int cols, int timeLimit);
    void showMenu();
    void gameOver(String message, String title, int messageType);
}