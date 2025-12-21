package View;

import Controller.Viewable;
import Controller.ControllerFacade; // The concrete implementation
import Model.*;

import java.io.IOException;


public class ViewAdapter implements Controllable{
    private final Viewable controller;

    public ViewAdapter() {
        // Initialize the backend controller
        this.controller = new ControllerFacade();
    }

    @Override
    public boolean[] getCatalog() {
        Catalog cat = controller.getCatalog();
        return new boolean[] { cat.current, cat.allModesExist };
    }

    @Override
    public int[][] getGame(char level) throws NotFoundException, IOException, SolutionInvalidException {
        DifficultyEnum diff;
        switch (Character.toLowerCase(level)) {
            case 'e': diff = DifficultyEnum.EASY; break;
            case 'm': diff = DifficultyEnum.MEDIUM; break;
            case 'h': diff = DifficultyEnum.HARD; break;
            default: throw new IllegalArgumentException("Invalid level char: " + level);
        }

        Game game = controller.getGame(diff);
        return game.getBoard(); // Extract primitive array for View
    }

    @Override
    public void driveGames(String sourcePath) throws SolutionInvalidException, IOException {
        // Load the source file temporarily to create a Game object
        // Note: In a real app, we might need a loader method in Controller exposed for path string.
        // For this lab, assuming we load path via a helper or pass dummy Game if path loading logic is internal.
        // Here we assume we need to load the board from path first (Logic usually inside Controller).

        // Let's assume we pass a Game object loaded from that path using a util.
        // Since Viewable.driveGames takes a Game object, we need to bridge this.
        // For simplicity:
        StorageManager tempLoader = new StorageManager();
        int[][] board = tempLoader.loadGame(sourcePath);
        controller.driveGames(new Game(board));
    }

    @Override
    public boolean[][] verifyGame(int[][] gameBoard) {
        // The Viewable interface returns a String message ("valid", "invalid x,y...").
        // We need to parse this string to create the boolean[][] mask for the GUI.

        String result = controller.verifyGame(new Game(gameBoard));
        boolean[][] statusBoard = new boolean[9][9];

        // Initialize all as true (valid)
        for(int i=0; i<9; i++)
            for(int j=0; j<9; j++)
                statusBoard[i][j] = true;

        if (result.startsWith("invalid")) {
            // Parse coordinates "invalid 1,2 3,3"
            String coordsPart = result.substring("invalid".length()).trim();
            if (!coordsPart.isEmpty()) {
                String[] pairs = coordsPart.split(" ");
                for (String p : pairs) {
                    String[] xy = p.split(",");
                    int r = Integer.parseInt(xy[0]);
                    int c = Integer.parseInt(xy[1]);
                    statusBoard[r][c] = false; // Mark as invalid
                }
            }
        }

        return statusBoard;
    }

    @Override
    public int[][] solveGame(int[][] gameBoard) throws IOException {
        int[] solution = controller.solveGame(new Game(gameBoard));

        // The PDF says solveGame returns "int[][]" in Controllable [cite: 217]
        // containing "cell x, y and solution for each missing cell".
        // The Solver returns int[] (values only). We need to map them back to empty spots.

        // Find empty spots again to match values
        int count = 0;
        // Count empty to init result array (should be 5 based on logic)
        for (int[] row : gameBoard)
            for (int val : row) if (val == 0) count++;

        int[][] result = new int[count][3]; // x, y, value

        int k = 0;
        int solIdx = 0;
        if (solution != null) {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (gameBoard[i][j] == 0) {
                        result[k][0] = i;
                        result[k][1] = j;
                        result[k][2] = solution[solIdx++];
                        k++;
                    }
                }
            }
        }
        return result;
    }

    @Override
    public void logUserAction(UserAction userAction) throws IOException {
        // Convert View object to String for Controller
        controller.logUserAction(userAction.toString());
    }

    @Override
    public UserAction undo() throws IOException {
        String log = controller.undo(); // Returns "x,y,val,prev"
        if (log == null) return null; // No moves to undo

        String[] parts = log.split(",");
        return new UserAction(
                Integer.parseInt(parts[0]), // x
                Integer.parseInt(parts[1]), // y
                Integer.parseInt(parts[2]), // val (current)
                Integer.parseInt(parts[3])  // prev (to restore)
        );
    }

    @Override
    public void saveCurrentState(int[][] board) throws IOException {
        controller.saveCurrentState(new Game(board));
    }
    @Override
    public int[][] loadIncompleteGame() throws IOException, SolutionInvalidException {
        Game game = controller.loadIncompleteGame();
        return game.getBoard();
    }
    @Override
    public void gameFinished() {
        StorageManager storageManager = new StorageManager();
        storageManager.deleteIncompleteGame();
    }
}
