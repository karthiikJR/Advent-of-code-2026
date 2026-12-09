import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class Day9 {

    public static void main(String[] args) {
        System.out.println("Day 9");

        var mainBoard = new Mainboard();
        var grid = mainBoard.readFile();

        long result = mainBoard.findTracesToPrint(grid);

        System.out.println("Total time in microseconds: " + result);
    }
}

class Mainboard {

    private final Map<Character, Integer> microSec = Map.of(
        '|', 2,
        '-', 3,
        'F', 5,
        '7', 7,
        'L', 11,
        'J', 13
    );

    // Direction indexes: UP, DOWN, LEFT, RIGHT
    private final int[] dr = { -1, 1, 0, 0 };
    private final int[] dc = { 0, 0, -1, 1 };

    private final int[] opposite = { 1, 0, 3, 2 };

    private final char[] shapes = { '|', '-', 'F', '7', 'L', 'J' };

    // Connections: UP, DOWN, LEFT, RIGHT
    private final int[][] connections = {
        { 1, 1, 0, 0 }, // |
        { 0, 0, 1, 1 }, // -
        { 0, 1, 0, 1 }, // F
        { 0, 1, 1, 0 }, // 7
        { 1, 0, 0, 1 }, // L
        { 1, 0, 1, 0 }, // J
    };

    private final int ALL_SHAPES = (1 << 6) - 1;

    public long findTracesToPrint(List<char[]> grid) {
        int rows = grid.size();
        int cols = grid.get(0).length;

        // Each cell stores its possible pipe shapes.
        int[][] possibilities = new int[rows][cols];

        // Initialize the possibilities.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char tile = grid.get(r)[c];

                if (tile == '#') {
                    possibilities[r][c] = 0;
                } else if (tile == '.') {
                    possibilities[r][c] = ALL_SHAPES;
                } else {
                    possibilities[r][c] = 1 << getShapeIndex(tile);
                }
            }
        }

        // Solve using propagation and backtracking.
        int[][] solution = solve(possibilities, rows, cols);

        if (solution == null) {
            throw new IllegalStateException("No valid circuit found!");
        }

        // Update the original grid.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (solution[r][c] != 0) {
                    int shapeIndex = Integer.numberOfTrailingZeros(
                        solution[r][c]
                    );

                    grid.get(r)[c] = shapes[shapeIndex];
                }
            }
        }

        // Calculate printing time.
        long totalTime = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char tile = grid.get(r)[c];

                if (!microSec.containsKey(tile)) {
                    continue;
                }

                long positionFactor = 1L + r + 1000L * c;

                totalTime += microSec.get(tile) * positionFactor;
            }
        }

        return totalTime;
    }

    // Main solving method.
    private int[][] solve(int[][] possibilities, int rows, int cols) {
        // First, repeatedly eliminate impossible shapes.
        if (!propagate(possibilities, rows, cols)) {
            return null;
        }

        // All traces must be potentially connected.
        if (!isPotentiallyConnected(possibilities, rows, cols)) {
            return null;
        }

        // Find an unresolved cell with the fewest possibilities.
        int bestRow = -1;
        int bestCol = -1;
        int minOptions = 7;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int count = Integer.bitCount(possibilities[r][c]);

                if (count > 1 && count < minOptions) {
                    minOptions = count;
                    bestRow = r;
                    bestCol = c;
                }
            }
        }

        // No unresolved cells remain.
        // Every pipe is assigned and the circuit is connected.
        if (bestRow == -1) {
            return possibilities;
        }

        // Try each possible shape for the selected cell.
        int candidates = possibilities[bestRow][bestCol];

        for (int i = 0; i < shapes.length; i++) {
            int candidate = 1 << i;

            if ((candidates & candidate) == 0) {
                continue;
            }

            // Create an independent copy for this attempt.
            int[][] next = copyGrid(possibilities);

            // Temporarily assign this shape.
            next[bestRow][bestCol] = candidate;

            // Try solving the resulting board.
            int[][] result = solve(next, rows, cols);

            if (result != null) {
                return result;
            }
        }

        // None of the candidates worked.
        return null;
    }

    // Your repeated while-loop deduction.
    private boolean propagate(int[][] possibilities, int rows, int cols) {
        boolean changed;

        do {
            changed = false;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int current = possibilities[r][c];

                    if (current == 0) {
                        continue;
                    }

                    int remaining = current;

                    for (int i = 0; i < shapes.length; i++) {
                        int shapeBit = 1 << i;

                        if ((current & shapeBit) == 0) {
                            continue;
                        }

                        // Check all four directions.
                        for (int d = 0; d < 4; d++) {
                            if (
                                !isCompatible(
                                    r,
                                    c,
                                    i,
                                    d,
                                    possibilities,
                                    rows,
                                    cols
                                )
                            ) {
                                remaining &= ~shapeBit;
                                break;
                            }
                        }
                    }

                    if (remaining == 0) {
                        return false;
                    }

                    if (remaining != current) {
                        possibilities[r][c] = remaining;
                        changed = true;
                    }
                }
            }
        } while (changed);

        return true;
    }

    // Check whether a candidate shape can connect to its neighbor.
    private boolean isCompatible(
        int r,
        int c,
        int shapeIndex,
        int d,
        int[][] possibilities,
        int rows,
        int cols
    ) {
        int nr = r + dr[d];
        int nc = c + dc[d];

        boolean connects = connections[shapeIndex][d] == 1;

        // Cannot connect outside the board.
        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
            return !connects;
        }

        int neighborOptions = possibilities[nr][nc];

        // Obstruction.
        if (neighborOptions == 0) {
            return !connects;
        }

        int oppositeDirection = opposite[d];

        // At least one neighboring shape must agree.
        for (int i = 0; i < shapes.length; i++) {
            if ((neighborOptions & (1 << i)) == 0) {
                continue;
            }

            boolean neighborConnects = connections[i][oppositeDirection] == 1;

            if (connects == neighborConnects) {
                return true;
            }
        }

        return false;
    }

    // Necessary connectivity check using all still-possible connections.
    private boolean isPotentiallyConnected(
        int[][] possibilities,
        int rows,
        int cols
    ) {
        boolean[][] visited = new boolean[rows][cols];

        int startRow = -1;
        int startCol = -1;
        int totalTraces = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (possibilities[r][c] != 0) {
                    totalTraces++;

                    if (startRow == -1) {
                        startRow = r;
                        startCol = c;
                    }
                }
            }
        }

        if (totalTraces == 0) {
            return false;
        }

        ArrayDeque<int[]> queue = new ArrayDeque<>();

        queue.add(new int[] { startRow, startCol });
        visited[startRow][startCol] = true;

        int visitedCount = 0;

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();

            int r = cell[0];
            int c = cell[1];

            visitedCount++;

            for (int d = 0; d < 4; d++) {
                int nr = r + dr[d];
                int nc = c + dc[d];

                if (
                    nr < 0 ||
                    nr >= rows ||
                    nc < 0 ||
                    nc >= cols ||
                    visited[nr][nc] ||
                    possibilities[nr][nc] == 0
                ) {
                    continue;
                }

                // Is a connection possible between these two cells?
                if (canConnect(possibilities[r][c], possibilities[nr][nc], d)) {
                    visited[nr][nc] = true;
                    queue.add(new int[] { nr, nc });
                }
            }
        }

        return visitedCount == totalTraces;
    }

    // Check whether two cells have at least one possible shared connection.
    private boolean canConnect(int aOptions, int bOptions, int direction) {
        for (int a = 0; a < shapes.length; a++) {
            if ((aOptions & (1 << a)) == 0 || connections[a][direction] == 0) {
                continue;
            }

            for (int b = 0; b < shapes.length; b++) {
                if ((bOptions & (1 << b)) == 0) {
                    continue;
                }

                if (connections[b][opposite[direction]] == 1) {
                    return true;
                }
            }
        }

        return false;
    }

    private int[][] copyGrid(int[][] original) {
        int[][] copy = new int[original.length][];

        for (int r = 0; r < original.length; r++) {
            copy[r] = original[r].clone();
        }

        return copy;
    }

    private int getShapeIndex(char shape) {
        for (int i = 0; i < shapes.length; i++) {
            if (shapes[i] == shape) {
                return i;
            }
        }

        throw new IllegalArgumentException("Unknown pipe: " + shape);
    }

    public List<char[]> readFile() {
        List<char[]> grid = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 9/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    grid.add(line.trim().toCharArray());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return grid;
    }
}
