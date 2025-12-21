package Model;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class StorageManager {
    private static final String BASE_PATH = "sudoku_games"; // Root folder
    private static final String INCOMPLETE_FOLDER = "incomplete";
    private static final String LOG_FILE = "game.log";
    private static final String GAME_FILE = "current.txt";

    public StorageManager() {
        // Create directories if they don't exist
        createDirIfNotExists(BASE_PATH);
        createDirIfNotExists(BASE_PATH + File.separator + "easy");
        createDirIfNotExists(BASE_PATH + File.separator + "medium");
        createDirIfNotExists(BASE_PATH + File.separator + "hard");
        createDirIfNotExists(BASE_PATH + File.separator + INCOMPLETE_FOLDER);
    }

    private void createDirIfNotExists(String path) {
        File dir = new File(path);
        if (!dir.exists()) dir.mkdirs();
    }

    // --- Catalog Logic ---

    public Catalog getCatalog() {
        boolean hasIncomplete = checkIncompleteGame();
        boolean hasAllModes = checkFolder("easy") && checkFolder("medium") && checkFolder("hard");
        return new Catalog(hasIncomplete, hasAllModes);
    }

    private boolean checkIncompleteGame() {
        File folder = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
        return files != null && files.length > 0;
    }

    private boolean checkFolder(String folderName) {
        File folder = new File(BASE_PATH + File.separator + folderName);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
        return files != null && files.length > 0;
    }

    // --- Save & Load Logic ---

    public void saveGame(int[][] board, String folderName, String fileName) throws IOException {
        String path = BASE_PATH + File.separator + folderName + File.separator + fileName;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (int[] row : board) {
                for (int val : row) {
                    writer.write(val + " ");
                }
                writer.newLine();
            }
        }
    }

    public int[][] loadGame(String filePath) throws IOException, SolutionInvalidException {
        List<String> lines = Files.readAllLines(Paths.get(filePath));
        int[][] board = new int[9][9];

        if (lines.size() < 9) throw new SolutionInvalidException("File has fewer than 9 rows");

        for (int i = 0; i < 9; i++) {
            String[] parts = lines.get(i).trim().split("\\s+"); // Split by whitespace
            if (parts.length < 9) throw new SolutionInvalidException("Row " + i + " has fewer than 9 numbers");
            for (int j = 0; j < 9; j++) {
                try {
                    board[i][j] = Integer.parseInt(parts[j]);
                } catch (NumberFormatException e) {
                    throw new SolutionInvalidException("Invalid number at " + i + "," + j);
                }
            }
        }
        return board;
    }

    // Gets a random game file from a difficulty folder
    public String getRandomGamePath(DifficultyEnum level) throws NotFoundException {
        String folderName = level.name().toLowerCase();
        File folder = new File(BASE_PATH + File.separator + folderName);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            throw new NotFoundException("No games found for level: " + level);
        }

        // Simple random selection
        return files[new Random().nextInt(files.length)].getAbsolutePath();
    }

    // --- Logging for Undo (Module Requirement 8) ---

    public void logMove(int x, int y, int val, int prev) throws IOException {
        // Append to log file: (x, y, val, prev)
        String logEntry = String.format("%d,%d,%d,%d", x, y, val, prev);
        File logFile = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER + File.separator + LOG_FILE);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) { // true for append
            writer.write(logEntry);
            writer.newLine();
        }
    }

    public String undoLastLog() throws IOException {
        File logFile = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER + File.separator + LOG_FILE);
        if (!logFile.exists()) return null;

        List<String> lines = Files.readAllLines(logFile.toPath());
        if (lines.isEmpty()) return null;

        String lastLine = lines.get(lines.size() - 1);

        // Remove last line
        lines.remove(lines.size() - 1);
        Files.write(logFile.toPath(), lines);

        return lastLine; // Returns "x,y,val,prev" to be parsed by Controller
    }

    // Clean up current game when finished or invalid
    public void clearIncompleteFolder() {
        File folder = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER);
        File[] files = folder.listFiles();
        if(files != null) {
            for(File f : files) f.delete();
        }
    }

    public int[][] loadIncompleteGame() throws IOException, SolutionInvalidException {
        String path = BASE_PATH + File.separator + INCOMPLETE_FOLDER + File.separator + "current.txt";
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("No incomplete game file found at: " + path);
        }
        return loadGame(path);
    }

    public void saveCurrentIncompleteGame(int[][] board) throws IOException {
        saveGame(board, "incomplete", "current.txt");
    }
    public void deleteIncompleteGame() {
        File gameFile = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER + File.separator + "current.txt");
        File logFile = new File(BASE_PATH + File.separator + INCOMPLETE_FOLDER + File.separator + LOG_FILE);

        if(gameFile.exists()) gameFile.delete();
        if(logFile.exists()) logFile.delete();
    }
}
