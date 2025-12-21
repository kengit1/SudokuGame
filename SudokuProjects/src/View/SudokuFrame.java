package View;

import Model.NotFoundException;
import Model.SolutionInvalidException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;

public class SudokuFrame extends JFrame {
    private final Controllable controller;
    private final JTextField[][] cells = new JTextField[9][9];
    private JButton btnVerify;
    private JButton btnSolve;
    private JButton btnUndo;
    private JLabel statusLabel;

    public SudokuFrame(Controllable controller) {
        this.controller = controller;

        // 1. Setup Basic Window
        setTitle("Sudoku Game - Lab 10");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout());

        // 2. Initialize UI Components (Empty Board first)
        initializeUI();

        // 3. Start the Logic Flow (Check Catalog, Load Game, etc.)
        // We do this after showing the window or slightly before
        SwingUtilities.invokeLater(this::startGameFlow);
    }

    private void initializeUI() {
        // --- Center: The 9x9 Grid ---
        JPanel boardPanel = new JPanel(new GridLayout(9, 9));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font font = new Font("SansSerif", Font.BOLD, 20);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j] = new JTextField();
                cells[i][j].setHorizontalAlignment(JTextField.CENTER);
                cells[i][j].setFont(font);

                // Styling: Add thick borders for 3x3 boxes
                int top = (i % 3 == 0) ? 3 : 1;
                int left = (j % 3 == 0) ? 3 : 1;
                int bottom = (i == 8) ? 3 : 1;
                int right = (j == 8) ? 3 : 1;
                cells[i][j].setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));

                // Add Listener for Logging User Actions (Undo requirement)
                final int r = i;
                final int c = j;
                cells[i][j].addActionListener(e -> logMove(r, c)); // Logs when user hits Enter

                boardPanel.add(cells[i][j]);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // --- Bottom: Control Buttons ---
        JPanel controlPanel = new JPanel();
        btnVerify = new JButton("Verify");
        btnSolve = new JButton("Solve (Last 5)");
        btnUndo = new JButton("Undo");
        // btnSolve.setEnabled(false); // Logic to enable only when 5 left can be added

        btnVerify.addActionListener(this::onVerifyClicked);
        btnSolve.addActionListener(this::onSolveClicked);
        btnUndo.addActionListener(this::onUndoClicked);

        controlPanel.add(btnVerify);
        controlPanel.add(btnSolve);
        controlPanel.add(btnUndo);
        add(controlPanel, BorderLayout.SOUTH);

        // --- Top: Status ---
        statusLabel = new JLabel("Welcome to Sudoku");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(statusLabel, BorderLayout.NORTH);
    }

    private void onUndoClicked(ActionEvent actionEvent) {
        try {
            UserAction lastAction = controller.undo();

            if (lastAction != null) {
                int r = lastAction.x;
                int c = lastAction.y;
                int previousValue = lastAction.prev;

                // Revert GUI
                cells[r][c].setText(previousValue == 0 ? "" : String.valueOf(previousValue));
                cells[r][c].setBackground(Color.YELLOW);

                // 🔥 FIX: Save reverted board to current.txt
                int[][] currentBoard = parseBoard();
                controller.saveCurrentState(currentBoard);

                System.out.println("Undid move at " + r + "," + c);
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to undo!");
            }
        } catch (IOException ex) {
            handleError(ex);
        }
    }


    // --- The Logic Flow specified in PDF (Page 4) ---
    private void startGameFlow() {
        boolean[] catalog = controller.getCatalog();
        boolean hasUnfinished = catalog[0];
        boolean hasAllModes = catalog[1];

        try {
            if (hasUnfinished) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "Unfinished game found. Do you want to continue?",
                        "Resume Game", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                        int[][] savedBoard = controller.loadIncompleteGame();
                        displayBoard(savedBoard);
                        statusLabel.setText("Resumed incomplete game.");
                        return;
                }
            }

            if (hasAllModes) {
                askDifficultyAndLoad();
            } else {
                // Ask for Solved File
                JOptionPane.showMessageDialog(this,
                        "No games found. Please provide a Solved Sudoku file to generate levels.",
                        "Setup Required", JOptionPane.WARNING_MESSAGE);

                JFileChooser fileChooser = new JFileChooser();
                int result = fileChooser.showOpenDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    controller.driveGames(selectedFile.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Games generated successfully!");
                    askDifficultyAndLoad();
                } else {
                    System.exit(0); // User cancelled
                }
            }
        } catch (Exception e) {
            handleError(e);
            } catch (SolutionInvalidException e) {
            throw new RuntimeException(e);
        }
    }

    private void displayBoard(int[][] board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != 0) {
                    cells[i][j].setText(String.valueOf(board[i][j]));
                    cells[i][j].setForeground(Color.BLUE);
                } else {
                    cells[i][j].setText("");
                    cells[i][j].setEditable(true);
                    cells[i][j].setForeground(Color.BLACK);
                }
                cells[i][j].setBackground(Color.WHITE);
            }
        }
    }

    private void askDifficultyAndLoad() {
        String[] options = {"Easy", "Medium", "Hard"};
        int choice = JOptionPane.showOptionDialog(this, "Choose Difficulty", "New Game",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        char diff = 'e';
        if (choice == 1) diff = 'm';
        if (choice == 2) diff = 'h';

        try {
            loadGameAndDisplay(diff);
        } catch (Exception e) {
            handleError(e);
        } catch (NotFoundException e) {
            throw new RuntimeException(e);
        } catch (SolutionInvalidException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadGameAndDisplay(char diff) throws Exception, NotFoundException, SolutionInvalidException {
        int[][] board = controller.getGame(diff);
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != 0) {
                    cells[i][j].setText(String.valueOf(board[i][j]));
                    cells[i][j].setEditable(false); // Pre-filled cells are read-only
                    cells[i][j].setForeground(Color.BLUE);
                } else {
                    cells[i][j].setText("");
                    cells[i][j].setEditable(true);
                    cells[i][j].setForeground(Color.BLACK);
                }
                // Reset background
                cells[i][j].setBackground(Color.WHITE);
            }
        }
        statusLabel.setText("Game Loaded. Difficulty: " + (diff == 'e' ? "Easy" : diff == 'm' ? "Medium" : "Hard"));
    }

    // --- Actions ---

    private void onVerifyClicked(ActionEvent e) {
        int[][] currentBoard = parseBoard();
        boolean[][] status = controller.verifyGame(currentBoard);

        boolean allValid = true;
        for(int i=0; i<9; i++) {
            for(int j=0; j<9; j++) {
                if(!status[i][j]) {
                    cells[i][j].setBackground(Color.RED);
                    allValid = false;
                } else {
                    cells[i][j].setBackground(Color.WHITE);
                }
            }
        }

        if(allValid) {
            // Check if board is FULL (no zeros)
            boolean isFull = true;
            for(int[] row : currentBoard) for(int val : row) if(val == 0) isFull = false;

            if (isFull) {
                JOptionPane.showMessageDialog(this, "Congratulations! Puzzle Solved.");
                try {
                    controller.gameFinished();
                    statusLabel.setText("Game Won! Files cleared.");
                } catch (Exception ex) { ex.printStackTrace(); }
            } else {
                JOptionPane.showMessageDialog(this, "Board is Valid so far!");
            }
        }
    }

    private void onSolveClicked(ActionEvent e){
        int[][] currentBoard = parseBoard();

        // Count empty
        int emptyCount = 0;
        for(int[] row : currentBoard) for(int val : row) if(val == 0) emptyCount++;

        if (emptyCount != 5) {
            JOptionPane.showMessageDialog(this,
                    "Solver only works when exactly 5 cells are empty.\nCurrent empty: " + emptyCount,
                    "Solver Constraint", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int[][] solution = controller.solveGame(currentBoard);
            if (solution != null && solution.length > 0) {
                for (int[] move : solution) {
                    int r = move[0];
                    int c = move[1];
                    int val = move[2];
                    cells[r][c].setText(String.valueOf(val));
                    cells[r][c].setForeground(new Color(0, 150, 0)); // Green for solved
                }
                statusLabel.setText("Solved successfully!");
                try {
                    controller.gameFinished(); // <--- هنا تحذف الملفات
                } catch (Exception ex) { ex.printStackTrace(); }
            } else {
                JOptionPane.showMessageDialog(this, "No solution found or invalid state.");
            }
        } catch (IOException ex) {
            handleError(ex);
        }
    }

    private void logMove(int r, int c) {
        try {
            String text = cells[r][c].getText();
            int val = text.isEmpty() ? 0 : Integer.parseInt(text);
            // Assuming we tracked 'prev' value somewhere, or just log 0 for now as simplified logic
            controller.logUserAction(new UserAction(r, c, val, 0));
            int[][] currentBoard = parseBoard(); // Helper method to get current grid as int[][]
            controller.saveCurrentState(currentBoard);
            System.out.println("Logged move at " + r + "," + c);
        } catch (NumberFormatException ex) {
            // Ignore non-number inputs
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // Helper to scrape data from UI to int[][]
    private int[][] parseBoard() {
        int[][] board = new int[9][9];
        for(int i=0; i<9; i++) {
            for(int j=0; j<9; j++) {
                String txt = cells[i][j].getText().trim();
                try {
                    board[i][j] = txt.isEmpty() ? 0 : Integer.parseInt(txt);
                } catch (NumberFormatException e) {
                    board[i][j] = 0; // Treat invalid text as empty
                }
            }
        }
        return board;
    }

    private void handleError(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
