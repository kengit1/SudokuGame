package Controller;

import model.*;

import java.io.IOException;

public interface Viewable {
    Catalog getCatalog();

    // Returns a random game with the specified difficulty
    // Note: the Game class is the representation of the sudoku game in the controller
    Game getGame(DifficultyEnum level) throws NotFoundException, IOException, SolutionInvalidException;

    // Gets a sourceSolution and generates three levels of difficulty
    void driveGames(Game sourceGame) throws SolutionInvalidException, IOException;

    // Given a game, checks validity and status
    // Returns: "valid", "incomplete", or "invalid <coordinates>"
    String verifyGame(Game game);

    // Returns the correct combination for the missing numbers
    int[] solveGame(Game game);

    // Logs the user action
    void logUserAction(String userAction) throws IOException;

    String undo() throws IOException;

    void saveCurrentState(Game game) throws IOException;

    Game loadIncompleteGame() throws IOException, SolutionInvalidException;


}
