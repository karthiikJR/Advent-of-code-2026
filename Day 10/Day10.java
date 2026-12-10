import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

class Day10 {

    public static void main(String[] args) {
        System.out.println("Day 10");

        var map = new CrystalMap();
        var regions = map.readFile();

        long result = 1;

        for (int i = 0; i < regions.size(); i++) {
            int minimum = map.findMinimumInstructions(regions.get(i));

            System.out.println("Region " + (i + 1) + ": " + minimum);

            result *= minimum;
        }

        System.out.println("Final result: " + result);
    }
}

class CrystalMap {

    private final int[] dr = { -1, 1, 0, 0 };
    private final int[] dc = { 0, 0, -1, 1 };

    public int findMinimumInstructions(List<char[]> grid) {
        int rows = grid.size();
        int cols = grid.get(0).length;

        List<Integer> robots = new ArrayList<>();
        List<Integer> shelters = new ArrayList<>();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char tile = grid.get(r)[c];

                if (tile == '@') {
                    robots.add(r * cols + c);
                } else if (tile == 'S') {
                    shelters.add(r * cols + c);
                }
            }
        }

        if (robots.size() != shelters.size()) {
            throw new IllegalStateException(
                "Number of robots and shelters do not match!"
            );
        }

        int[] startPositions = robots
            .stream()
            .mapToInt(Integer::intValue)
            .toArray();

        // Precompute the next position for every cell and direction.
        int[][] nextPosition = buildNextPositions(grid);

        // Precompute the distance from every walkable cell
        // to its nearest shelter.
        int[] distances = calculateShelterDistances(grid, shelters);

        return aStar(startPositions, nextPosition, distances);
    }

    private int aStar(
        int[] startPositions,
        int[][] nextPosition,
        int[] distances
    ) {
        PriorityQueue<SearchNode> queue = new PriorityQueue<>(
            Comparator.comparingInt(
                (SearchNode node) -> node.g + node.h
            ).thenComparingInt(node -> node.h)
        );

        Map<State, Integer> bestG = new HashMap<>();

        State start = new State(startPositions);
        int startH = heuristic(start, distances);

        queue.add(new SearchNode(start, 0, startH));
        bestG.put(start, 0);

        while (!queue.isEmpty()) {
            SearchNode current = queue.poll();

            // Ignore outdated queue entries.
            if (current.g != bestG.get(current.state)) {
                continue;
            }

            // All robots are on shelters.
            if (current.h == 0) {
                return current.g;
            }

            // Try UP, DOWN, LEFT, RIGHT.
            for (int direction = 0; direction < 4; direction++) {
                int[] nextPositions = new int[current.state.positions.length];

                for (int i = 0; i < current.state.positions.length; i++) {
                    int position = current.state.positions[i];
                    nextPositions[i] = nextPosition[direction][position];
                }

                State nextState = new State(nextPositions);

                // No point revisiting the same configuration.
                if (nextState.equals(current.state)) {
                    continue;
                }

                int nextG = current.g + 1;

                Integer previousG = bestG.get(nextState);

                if (previousG != null && previousG <= nextG) {
                    continue;
                }

                int nextH = heuristic(nextState, distances);

                bestG.put(nextState, nextG);

                queue.add(new SearchNode(nextState, nextG, nextH));
            }
        }

        return -1;
    }

    private int heuristic(State state, int[] distances) {
        int maximumDistance = 0;

        for (int position : state.positions) {
            int distance = distances[position];

            if (distance == -1) {
                return Integer.MAX_VALUE;
            }

            maximumDistance = Math.max(maximumDistance, distance);
        }

        return maximumDistance;
    }

    private int[][] buildNextPositions(List<char[]> grid) {
        int rows = grid.size();
        int cols = grid.get(0).length;

        int[][] nextPosition = new int[4][rows * cols];

        for (int direction = 0; direction < 4; direction++) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int position = r * cols + c;

                    int nr = r + dr[direction];
                    int nc = c + dc[direction];

                    if (
                        nr < 0 ||
                        nr >= rows ||
                        nc < 0 ||
                        nc >= cols ||
                        grid.get(nr)[nc] == '#'
                    ) {
                        nextPosition[direction][position] = position;
                    } else {
                        nextPosition[direction][position] = nr * cols + nc;
                    }
                }
            }
        }

        return nextPosition;
    }

    private int[] calculateShelterDistances(
        List<char[]> grid,
        List<Integer> shelters
    ) {
        int rows = grid.size();
        int cols = grid.get(0).length;

        int[] distances = new int[rows * cols];
        Arrays.fill(distances, -1);

        ArrayDeque<Integer> queue = new ArrayDeque<>();

        // Start BFS from every shelter simultaneously.
        for (int shelter : shelters) {
            distances[shelter] = 0;
            queue.add(shelter);
        }

        while (!queue.isEmpty()) {
            int position = queue.poll();

            int r = position / cols;
            int c = position % cols;

            for (int direction = 0; direction < 4; direction++) {
                int nr = r + dr[direction];
                int nc = c + dc[direction];

                if (
                    nr < 0 ||
                    nr >= rows ||
                    nc < 0 ||
                    nc >= cols ||
                    grid.get(nr)[nc] == '#'
                ) {
                    continue;
                }

                int next = nr * cols + nc;

                if (distances[next] != -1) {
                    continue;
                }

                distances[next] = distances[position] + 1;
                queue.add(next);
            }
        }

        return distances;
    }

    public List<List<char[]>> readFile() {
        List<List<char[]>> regions = new ArrayList<>();
        List<char[]> currentRegion = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 10/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    if (!currentRegion.isEmpty()) {
                        regions.add(currentRegion);
                        currentRegion = new ArrayList<>();
                    }

                    continue;
                }

                currentRegion.add(line.trim().toCharArray());
            }

            if (!currentRegion.isEmpty()) {
                regions.add(currentRegion);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return regions;
    }

    // A configuration of all robots.
    // Sorting makes robot identities irrelevant.
    static class State {

        final int[] positions;
        private final int hash;

        State(int[] positions) {
            this.positions = positions.clone();

            Arrays.sort(this.positions);

            this.hash = Arrays.hashCode(this.positions);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof State other)) {
                return false;
            }

            return Arrays.equals(positions, other.positions);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    // A* queue entry.
    static class SearchNode {

        final State state;
        final int g;
        final int h;

        SearchNode(State state, int g, int h) {
            this.state = state;
            this.g = g;
            this.h = h;
        }
    }
}
