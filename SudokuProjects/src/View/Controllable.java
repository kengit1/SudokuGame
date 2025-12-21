package view;

import model.NotFoundException;
import model.SolutionInvalidException;

import java.io.IOException;

public interface Controllable {

    // Returns boolean array: [0] = hasIncomplete, [1] = hasAllModes
    boolean[] getCatalog();

    // level: 'e' for easy, 'm' for medium, 'h' for hard
    int[][] getGame(char level) throws NotFoundException, IOException, SolutionInvalidException;

    void driveGames(String sourcePath) throws SolutionInvalidException, IOException;

    // A boolean array which says if a specific cell is correct or invalid
    // Note: The PDF description implies returning status, but signature says bool[][].
    // We will follow the requirement to identify invalid cells.
    boolean[][] verifyGame(int[][] game);

    // contains the cell x, y and solution for each missing cell
    int[][] solveGame(int[][] game) throws IOException; // Throws InvalidGame in PDF, generalized here

    // Logs the user action
    void logUserAction(UserAction userAction) throws IOException;

    UserAction undo() throws IOException;

    void saveCurrentState(int[][] board) throws IOException;

    int[][] loadIncompleteGame() throws IOException, SolutionInvalidException;

    void gameFinished();
}
