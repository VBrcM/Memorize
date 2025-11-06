public class Difficulty {
    public final int rows;
    public final int cols;
    public final int timeLimit;
    public final String name;

    private Difficulty(String name, int rows, int cols, int timeLimit) {
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.timeLimit = timeLimit;
    }

    // Static final instances for standard difficulties
    public static final Difficulty EASY = new Difficulty("Easy", 4, 4, 60);
    public static final Difficulty NORMAL = new Difficulty("Normal", 6, 6, 45);
    public static final Difficulty HARD = new Difficulty("Hard", 8, 8, 30);
}