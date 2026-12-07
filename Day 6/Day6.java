import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

class Day6 {

    public static void main(String[] args) {
        Airfield airfield = new Airfield();

        Map<Integer, Set<Integer>> graph = airfield.readFile();

        List<Integer> corners = airfield.findCorners(graph);

        System.out.println("Corners: " + corners);

        // Reconstruct relative grid coordinates
        Map<Integer, GridPoint> gridCoordinates = airfield.findGridCoordinates(
            graph,
            corners
        );

        // Print relative coordinates for debugging
        for (var entry : gridCoordinates.entrySet()) {
            System.out.println(
                "Light " + entry.getKey() + " -> " + entry.getValue()
            );
        }

        // Calculate actual coordinates of light 2026
        Point result = airfield.findActualCoordinates(gridCoordinates, 2026);

        System.out.println("Light 2026: " + result);
    }
}

class Airfield {

    // Step 1: Find the four corners
    public List<Integer> findCorners(Map<Integer, Set<Integer>> graph) {
        List<Integer> corners = new ArrayList<>();

        for (var entry : graph.entrySet()) {
            if (entry.getValue().size() == 2) {
                corners.add(entry.getKey());
            }
        }

        if (corners.size() != 4) {
            throw new IllegalStateException(
                "Expected 4 corners, found " + corners.size()
            );
        }

        return corners;
    }

    // Step 2: BFS
    public Map<Integer, Integer> bfs(
        int start,
        Map<Integer, Set<Integer>> graph
    ) {
        Map<Integer, Integer> distances = new HashMap<>();
        Queue<Integer> queue = new ArrayDeque<>();

        distances.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int neighbour : graph.get(current)) {
                if (!distances.containsKey(neighbour)) {
                    distances.put(neighbour, distances.get(current) + 1);

                    queue.add(neighbour);
                }
            }
        }

        return distances;
    }

    // Step 3: Calculate relative (x,y) coordinates
    public Map<Integer, GridPoint> findGridCoordinates(
        Map<Integer, Set<Integer>> graph,
        List<Integer> corners
    ) {
        int cornerA = corners.get(0);

        Map<Integer, Integer> distanceA = bfs(cornerA, graph);

        // Distance between adjacent corners = N - 1
        int sideLength = Integer.MAX_VALUE;

        for (int corner : corners) {
            if (corner != cornerA) {
                sideLength = Math.min(sideLength, distanceA.get(corner));
            }
        }

        // Find two corners adjacent to A
        List<Integer> adjacentCorners = new ArrayList<>();

        for (int corner : corners) {
            if (corner != cornerA && distanceA.get(corner) == sideLength) {
                adjacentCorners.add(corner);
            }
        }

        if (adjacentCorners.size() != 2) {
            throw new IllegalStateException(
                "Could not identify adjacent corners"
            );
        }

        int cornerB = adjacentCorners.get(0);
        int cornerC = adjacentCorners.get(1);

        Map<Integer, Integer> distanceB = bfs(cornerB, graph);
        Map<Integer, Integer> distanceC = bfs(cornerC, graph);

        Map<Integer, GridPoint> coordinates = new HashMap<>();

        // Calculate coordinates of every light
        for (int light : graph.keySet()) {
            int dA = distanceA.get(light);
            int dB = distanceB.get(light);
            int dC = distanceC.get(light);

            int x = (dA - dB + sideLength) / 2;
            int y = (dA - dC + sideLength) / 2;

            coordinates.put(light, new GridPoint(x, y));
        }

        return coordinates;
    }

    // Step 4: Orient the grid using lights 1, 2 and 3
    // Step 5: Calculate the actual coordinates of target light
    public Point findActualCoordinates(
        Map<Integer, GridPoint> grid,
        int target
    ) {
        GridPoint p1 = grid.get(1);
        GridPoint p2 = grid.get(2);
        GridPoint p3 = grid.get(3);
        GridPoint targetPoint = grid.get(target);

        if (p1 == null || p2 == null || p3 == null || targetPoint == null) {
            throw new IllegalStateException(
                "Missing one or more required light IDs"
            );
        }

        // Known actual coordinates
        long x1 = 47,
            y1 = 30;
        long x2 = 29,
            y2 = 59;
        long x3 = 56,
            y3 = 35;

        // Grid coordinate differences
        long a = p2.x() - p1.x();
        long b = p2.y() - p1.y();

        long c = p3.x() - p1.x();
        long d = p3.y() - p1.y();

        // Actual coordinate differences
        long X = x2 - x1;
        long Y = y2 - y1;

        long X3 = x3 - x1;
        long Y3 = y3 - y1;

        // Determinant
        long determinant = a * d - b * c;

        if (determinant == 0) {
            throw new IllegalStateException(
                "Known lights cannot determine grid orientation"
            );
        }

        // U = actual coordinate movement for one grid X step
        long ux = (X * d - X3 * b) / determinant;
        long uy = (Y * d - Y3 * b) / determinant;

        // V = actual coordinate movement for one grid Y step
        long vx = (a * X3 - c * X) / determinant;
        long vy = (a * Y3 - c * Y) / determinant;

        // Target's position relative to light 1
        long dx = targetPoint.x() - p1.x();
        long dy = targetPoint.y() - p1.y();

        // Apply the coordinate transformation
        long actualX = x1 + dx * ux + dy * vx;
        long actualY = y1 + dx * uy + dy * vy;

        return new Point(actualX, actualY);
    }

    // Step 6: Read input
    public Map<Integer, Set<Integer>> readFile() {
        Map<Integer, Set<Integer>> graph = new HashMap<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 6/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("-");

                int light = Integer.parseInt(parts[0]);

                graph.putIfAbsent(light, new HashSet<>());

                for (String value : parts[1].split(",")) {
                    int connected = Integer.parseInt(value);

                    graph.putIfAbsent(connected, new HashSet<>());

                    graph.get(light).add(connected);
                    graph.get(connected).add(light);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return graph;
    }
}

record GridPoint(int x, int y) {}

record Point(long x, long y) {}
