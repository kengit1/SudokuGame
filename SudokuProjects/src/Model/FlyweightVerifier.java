package Model;

public class FlyweightVerifier {
    public boolean isValid(Game game, int[][] emptyCellsLocations, int[] proposedValues) {
        int[][] board = game.getBoard(); // Reference only

        // Check each proposed value against its row, col, and 3x3 box
        for (int k = 0; k < emptyCellsLocations.length; k++) {
            int r = emptyCellsLocations[k][0];
            int c = emptyCellsLocations[k][1];
            int val = proposedValues[k];

            if (!isSafe(board, r, c, val, emptyCellsLocations, proposedValues)) {
                return false;
            }
        }

        // Note: A full verifier would also check the rest of the board,
        // but for the solver's purpose (filling 5 holes), we assume the rest is valid.
        return true;
    }

    private boolean isSafe(int[][] board, int row, int col, int val,
                           int[][] emptyLocs, int[] proposedVals) {

        // 1. Check Row & Column in the original board
        for (int i = 0; i < 9; i++) {
            // Skip self
            if (i != col && board[row][i] == val) return false;
            if (i != row && board[i][col] == val) return false;
        }

        // 2. Check 3x3 Box in the original board
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if ((startRow + i) == row && (startCol + j) == col) continue; // Skip self
                if (board[startRow + i][startCol + j] == val) return false;
            }
        }

        // 3. CRITICAL: Check against other proposed values (Virtual Check)
        // because the board doesn't have them yet!
        for (int k = 0; k < emptyLocs.length; k++) {
            int otherR = emptyLocs[k][0];
            int otherC = emptyLocs[k][1];

            // If checking against self, skip
            if (otherR == row && otherC == col) continue;

            int otherVal = proposedVals[k];

            // Same Row?
            if (otherR == row && otherVal == val) return false;
            // Same Col?
            if (otherC == col && otherVal == val) return false;
            // Same 3x3 Box?
            if ((otherR / 3) == (row / 3) && (otherC / 3) == (col / 3) && otherVal == val) return false;
        }

        return true;
    }
}
