package Controller;

import model.*;
import model.SudokuSolver;

import java.io.IOException;
import java.util.List;

public class ControllerFacade implements Viewable{
    private final StorageManager storageManager;
    private final SudokuSolver solver;

    public ControllerFacade() {
        this.storageManager = new StorageManager();
        this.solver = new SudokuSolver();
    }

    @Override
    public Catalog getCatalog() {
        return storageManager.getCatalog();
    }

    @Override
    public Game getGame(DifficultyEnum level) throws NotFoundException, IOException, SolutionInvalidException {
        // 1. Get path to a random game of this difficulty
        String path = storageManager.getRandomGamePath(level);

        // 2. Load the board
        int[][] board = storageManager.loadGame(path);

        // 3. Return as Game object
        return new Game(board);
    }

    @Override
    public void driveGames(Game sourceGame) throws SolutionInvalidException, IOException {
        // 1. Verify source solution first
        if (!isValidCompleteBoard(sourceGame.getBoard())) {
            throw new SolutionInvalidException("Source game is invalid or incomplete.");
        }

        // 2. Generate levels by removing cells
        // Easy: remove 10, Medium: 20, Hard: 25
        generateAndSaveLevel(sourceGame, 10, "easy");
        generateAndSaveLevel(sourceGame, 20, "medium");
        generateAndSaveLevel(sourceGame, 25, "hard");
    }

    private void generateAndSaveLevel(Game source, int cellsToRemove, String folderName) throws IOException {
        // Create a deep copy of the board to modify
        int[][] newBoard = copyBoard(source.getBoard());

        // Use RandomPairs to pick cells to remove
        RandomPairs rng = new RandomPairs();
        List<int[]> pairs = rng.generateDistinctPairs(cellsToRemove);

        for (int[] pair : pairs) {
            newBoard[pair[0]][pair[1]] = 0; // 0 represents empty
        }

        // Save to storage
        String fileName = "generated_" + System.currentTimeMillis() + ".txt";
        storageManager.saveGame(newBoard, folderName, fileName);
    }

    @Override
    public String verifyGame(Game game) {
        int[][] board = game.getBoard();
        boolean incomplete = false;
        StringBuilder invalidCoords = new StringBuilder("invalid ");
        boolean isInvalid = false;

        // Check for duplicates and zeros
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board[i][j];
                if (val == 0) {
                    incomplete = true;
                } else {
                    if (!isSafe(board, i, j, val)) {
                        isInvalid = true;
                        invalidCoords.append(i).append(",").append(j).append(" ");
                    }
                }
            }
        }

        if (isInvalid) {
            return invalidCoords.toString().trim();
        } else if (incomplete) {
            return "incomplete";
        } else {
            return "valid";
        }
    }

    @Override
    public int[] solveGame(Game game) {
        // Delegate to the Solver Engine (Module 3)
        return solver.solve(game);
    }

    @Override
    public void logUserAction(String userAction) throws IOException {
        // 1. Parse the action
        String[] parts = userAction.split(",");
        int x = Integer.parseInt(parts[0].trim());
        int y = Integer.parseInt(parts[1].trim());
        int val = Integer.parseInt(parts[2].trim());
        int prev = Integer.parseInt(parts[3].trim());

        // 2. Save to Log (Existing logic)
        storageManager.logMove(x, y, val, prev);

        // 3. NEW: Update the 'current.txt' file in incomplete folder
        // This ensures we have the pair of files required by PDF
        // We need access to the current board state here.
        // Since Facade doesn't store state (Stateless), we usually pass the board or rely on the View
        // to call a separate 'saveState' method.

        // BUT, better approach for Lab:
        // The Sequence Diagram (Page 5) shows "updateGameInFolder" happening after "saveMove".
        // So, let's add a method to update the board file.
    }
    @Override
    public String undo() throws IOException {
        // Calls the storage logic we wrote in Module 2
        return storageManager.undoLastLog();
    }

    @Override
    public void saveCurrentState(Game game) throws IOException {
        // Save as "current.txt" in "incomplete" folder
        storageManager.saveGame(game.getBoard(), "incomplete", "current.txt");
    }

    @Override
    public Game loadIncompleteGame() throws IOException, SolutionInvalidException {
        int[][] board = storageManager.loadIncompleteGame();
        return new Game(board);
    }

    // --- Helper Methods ---

    private int[][] copyBoard(int[][] source) {
        int[][] dest = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(source[i], 0, dest[i], 0, 9);
        }
        return dest;
    }

    // Helper to check if a specific cell value is valid in its context
    private boolean isSafe(int[][] board, int row, int col, int val) {
        // Check row and column (excluding self)
        for (int i = 0; i < 9; i++) {
            if (i != col && board[row][i] == val) return false;
            if (i != row && board[i][col] == val) return false;
        }
        // Check 3x3 box
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if ((startRow + i) == row && (startCol + j) == col) continue;
                if (board[startRow + i][startCol + j] == val) return false;
            }
        }
        return true;
    }

    // Helper to check if the FULL board is valid and complete (for source verification)
    private boolean isValidCompleteBoard(int[][] board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] == 0) return false; // Must be complete
                if (!isSafe(board, i, j, board[i][j])) return false; // Must be valid
            }
        }
        return true;
    }
}
