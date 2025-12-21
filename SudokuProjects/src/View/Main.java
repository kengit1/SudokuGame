package View;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Run GUI code on the Event Dispatch Thread (Best Practice for Swing)
        SwingUtilities.invokeLater(() -> {
            try {
                // 1. Initialize the Controller (The Adapter acts as the Facade to the backend)
                // This internally sets up Storage, Solver, and Core Models.
                Controllable controller = new ViewAdapter();

                // 2. Initialize the View (GUI) and inject the Controller dependency
                SudokuFrame gui = new SudokuFrame(controller);

                // 3. Show the Game
                gui.setVisible(true);

                System.out.println("Application started successfully.");

            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Failed to start application.");
            }
        });
    }
}
