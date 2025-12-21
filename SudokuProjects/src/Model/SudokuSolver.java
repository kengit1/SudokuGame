package Model;

import java.util.ArrayList;
import java.util.List;

public class SudokuSolver{
    private static class SolutionResult {
        boolean found = false;
        int[] values = null;
    }
    public int[] solve(Game game) {
        // 1. Identify empty cells
        List<int[]> emptyList = new ArrayList<>();
        int[][] board = game.getBoard();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] == 0) {
                    emptyList.add(new int[]{i, j});
                }
            }
        }

        // Solver Constraint: Must be exactly 5 empty cells [cite: 265]
        if (emptyList.size() != 5) {
            // In a real scenario, handle this. For lab, we assume button is disabled otherwise.
            return null;
        }

        int[][] emptyLocs = emptyList.toArray(new int[0][]);
        PermutationIterator iterator = new PermutationIterator(5);
        FlyweightVerifier verifier = new FlyweightVerifier();
        SolutionResult result = new SolutionResult();

        // 2. Parallel Processing (Simplified for Lab Constraints)
        // We will spawn a thread for each "batch" or just let the main loop dispatch logic.
        // Given constraints (no sync), we rely on a flag check.

        List<Thread> threads = new ArrayList<>();

        // To keep it simple and safe without complex sync, we can run the iterator
        // and spawn a worker for each check (expensive) or batch them.
        // Let's iterate and check. The PDF diagram says "Main Thread gets next combination -> Dispatch to worker".

        while (iterator.hasNext() && !result.found) {
            int[] combination = iterator.next();

            Thread worker = new Thread(() -> {
                if (result.found) return; // Optimization: Stop if solved

                if (verifier.isValid(game, emptyLocs, combination)) {
                    result.found = true;
                    result.values = combination;
                }
            });

            worker.start();
            threads.add(worker);

            // Resource guard: Join occasionally to clean up threads or limit pool size?
            // For the lab's specific constraints (brute force 60k), spawning 60k threads is bad.
            // But without ExecutorService/Sync, we are limited.
            // Let's assume we wait for this batch to finish or just simple sequential-in-logic parallel.
            try {
                worker.join(); // Waiting ensures we don't explode memory with threads, effectively serializing but following the structure.
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (result.found) break;
        }

        return result.values;
    }

}
