import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

class Day7 {

    public static void main(String[] args) {
        System.out.println("Day 7");

        Shovel shovel = new Shovel();
        List<Shovel.Instruction> instructions = shovel.readFile();

        var position = shovel.findLocation(instructions, "SHOVEL");

        System.out.println(
            "Shovel position: " + "(" + position.x() + ", " + position.y() + ")"
        );

        var rockPosition = shovel.findLocation(instructions, "X");

        System.out.println(
            "Metamorphic Rock position: (" +
                rockPosition.x() +
                ", " +
                rockPosition.y() +
                ")"
        );
    }
}

class Shovel {

    /*
     * Solves all location coordinates using Gaussian Elimination.
     *
     * Each location is treated as an unknown variable, and every
     * instruction (EXACT, FROM, IN_BETWEEN) is converted into a
     * linear equation. X and Y coordinates are solved independently
     * using Gauss-Jordan elimination.
     *
     * This approach solves all constraints simultaneously, avoiding
     * dependency-order issues in iterative coordinate propagation.
     * It also detects contradictory and underdetermined systems.
     *
     * References:
     * - Gaussian Elimination: https://en.wikipedia.org/wiki/Gaussian_elimination
     * - Gauss-Jordan Elimination: https://en.wikipedia.org/wiki/Gaussian_elimination#Gauss%E2%80%93Jordan_elimination
     */
    public Position findLocation(
        List<Instruction> instructions,
        String target
    ) {
        Set<String> locations = new LinkedHashSet<>();

        for (Instruction instruction : instructions) {
            locations.add(instruction.location());
            locations.addAll(instruction.from());
        }

        List<String> names = new ArrayList<>(locations);

        Map<String, Integer> indexes = new HashMap<>();

        for (int i = 0; i < names.size(); i++) {
            indexes.put(names.get(i), i);
        }

        if (!indexes.containsKey(target)) {
            throw new RuntimeException("Unknown location: " + target);
        }

        int variableCount = names.size();
        int targetIndex = indexes.get(target);

        double[][] xMatrix = buildMatrix(
            instructions,
            indexes,
            variableCount,
            true
        );

        double[][] yMatrix = buildMatrix(
            instructions,
            indexes,
            variableCount,
            false
        );

        double x = solveForVariable(xMatrix, targetIndex, variableCount, "X");

        double y = solveForVariable(yMatrix, targetIndex, variableCount, "Y");

        return new Position(toInteger(x), toInteger(y));
    }

    private double[][] buildMatrix(
        List<Instruction> instructions,
        Map<String, Integer> indexes,
        int variableCount,
        boolean xAxis
    ) {
        double[][] matrix = new double[instructions.size()][variableCount + 1];

        for (int row = 0; row < instructions.size(); row++) {
            Instruction instruction = instructions.get(row);

            int locationIndex = indexes.get(instruction.location());

            switch (instruction.type()) {
                case EXACT -> {
                    matrix[row][locationIndex] = 1;

                    matrix[row][variableCount] = xAxis
                        ? instruction.position().x()
                        : instruction.position().y();
                }
                case FROM -> {
                    int referenceIndex = indexes.get(instruction.from().get(0));

                    matrix[row][locationIndex] += 1;
                    matrix[row][referenceIndex] -= 1;

                    matrix[row][variableCount] = xAxis
                        ? instruction.position().x()
                        : instruction.position().y();
                }
                case IN_BETWEEN -> {
                    int firstIndex = indexes.get(instruction.from().get(0));

                    int secondIndex = indexes.get(instruction.from().get(1));

                    matrix[row][locationIndex] += 2;
                    matrix[row][firstIndex] -= 1;
                    matrix[row][secondIndex] -= 1;
                }
            }
        }

        return matrix;
    }

    private double solveForVariable(
        double[][] matrix,
        int targetIndex,
        int variableCount,
        String axis
    ) {
        int rows = matrix.length;

        double[][] a = new double[rows][];

        for (int i = 0; i < rows; i++) {
            a[i] = matrix[i].clone();
        }

        int[] pivotRow = new int[variableCount];
        Arrays.fill(pivotRow, -1);

        int currentRow = 0;

        for (int col = 0; col < variableCount && currentRow < rows; col++) {
            int bestRow = currentRow;

            for (int r = currentRow + 1; r < rows; r++) {
                if (Math.abs(a[r][col]) > Math.abs(a[bestRow][col])) {
                    bestRow = r;
                }
            }

            if (Math.abs(a[bestRow][col]) < 1e-9) {
                continue;
            }

            double[] temp = a[currentRow];
            a[currentRow] = a[bestRow];
            a[bestRow] = temp;

            double pivot = a[currentRow][col];

            for (int j = col; j <= variableCount; j++) {
                a[currentRow][j] /= pivot;
            }

            for (int r = 0; r < rows; r++) {
                if (r == currentRow) continue;

                double factor = a[r][col];

                if (Math.abs(factor) < 1e-9) continue;

                for (int j = col; j <= variableCount; j++) {
                    a[r][j] -= factor * a[currentRow][j];
                }
            }

            pivotRow[col] = currentRow;
            currentRow++;
        }

        // Check for contradictory equations
        for (int r = 0; r < rows; r++) {
            boolean allZero = true;

            for (int c = 0; c < variableCount; c++) {
                if (Math.abs(a[r][c]) > 1e-9) {
                    allZero = false;
                    break;
                }
            }

            if (allZero && Math.abs(a[r][variableCount]) > 1e-9) {
                throw new RuntimeException(
                    "Contradictory equations in " + axis
                );
            }
        }

        int targetRow = pivotRow[targetIndex];

        if (targetRow == -1) {
            throw new RuntimeException("Target underdetermined for " + axis);
        }

        // Check whether target depends on any free variable
        for (int col = 0; col < variableCount; col++) {
            if (pivotRow[col] == -1 && Math.abs(a[targetRow][col]) > 1e-9) {
                throw new RuntimeException(
                    "Target not uniquely determined for " + axis
                );
            }
        }

        return a[targetRow][variableCount];
    }

    private int toInteger(double value) {
        long rounded = Math.round(value);

        if (Math.abs(value - rounded) > 1e-9) {
            throw new RuntimeException(
                "Coordinate is not an integer: " + value
            );
        }

        return Math.toIntExact(rounded);
    }

    public List<Instruction> readFile() {
        List<Instruction> instructions = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 7/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();

                String[] parts = line.split(" ");

                String location = parts[0];

                if (line.contains("is at")) {
                    String[] pos = parts[3].split(",");

                    Position position = new Position(
                        Integer.parseInt(pos[0]),
                        Integer.parseInt(pos[1])
                    );

                    instructions.add(
                        new Instruction(
                            location,
                            position,
                            Type.EXACT,
                            List.of()
                        )
                    );
                } else if (line.contains("is between")) {
                    instructions.add(
                        new Instruction(
                            location,
                            null,
                            Type.IN_BETWEEN,
                            List.of(parts[3], parts[5])
                        )
                    );
                } else {
                    String[] offset = parts[2].split(",");

                    Position position = new Position(
                        Integer.parseInt(offset[0]),
                        Integer.parseInt(offset[1])
                    );

                    instructions.add(
                        new Instruction(
                            location,
                            position,
                            Type.FROM,
                            List.of(parts[4])
                        )
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return instructions;
    }

    record Instruction(
        String location,
        Position position,
        Type type,
        List<String> from
    ) {}

    record Position(int x, int y) {}

    enum Type {
        EXACT,
        IN_BETWEEN,
        FROM,
    }
}
