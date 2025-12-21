package Model;

public class Game {
    private int[][] board;

    // Constructor explicitly connects by reference as per requirements
    public Game(int[][] board) {
        // IMPORTANT: DON'T COPY THE BOARD BY VALUE -> USE REFERENCES [cite: 173]
        this.board = board;
    }

    public int[][] getBoard() {
        return board;
    }

    // Helper to print board (Optional but good for debugging)
    public void printBoard() {
        for (int[] row : board) {
            for (int cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
    }
}
