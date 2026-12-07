import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

class Day7 {

    public static void main(String[] args) {
        System.out.println("Day 7");

        Shovel shovel = new Shovel();
        List<Shovel.Instruction> instructions = shovel.readFile();

        var position = shovel.findShovel(instructions);

        System.out.println(
            "Shovel position: " + "(" + position.x() + ", " + position.y() + ")"
        );
    }
}

class Shovel {

    public Position findShovel(List<Instruction> instructions) {
        Map<String, Instruction> instructionMap = new HashMap<>();

        for (Instruction instruction : instructions) {
            instructionMap.put(instruction.location(), instruction);
        }

        Instruction shovel = instructionMap.get("SHOVEL");

        Queue<Instruction> queue = new LinkedList<>();
        List<Instruction> flow = new ArrayList<>();

        Map<String, Position> positions = new HashMap<>();

        Set<String> visited = new HashSet<>();

        queue.offer(shovel);
        flow.add(shovel);
        visited.add(shovel.location());

        while (!queue.isEmpty()) {
            Instruction current = queue.poll();

            if (current.type() == Type.EXACT) {
                positions.put(current.location(), current.position());
                continue;
            }

            for (String reference : current.from()) {
                if (visited.contains(reference)) {
                    continue;
                }

                Instruction dependency = instructionMap.get(reference);

                visited.add(reference);

                if (dependency.type() == Type.EXACT) {
                    positions.put(dependency.location(), dependency.position());
                } else {
                    queue.offer(dependency);
                    flow.add(dependency);
                }
            }
        }

        // Traverse backwards
        while (!positions.containsKey("SHOVEL")) {

            for (int i = flow.size() - 1; i >= 0; i--) {
                Instruction current = flow.get(i);

                if (positions.containsKey(current.location())) {
                    continue;
                }

                Position result = null;

                if (current.type() == Type.FROM) {
                    Position base = positions.get(current.from().get(0));

                    if (base != null) {
                        result = new Position(
                            base.x() + current.position().x(),
                            base.y() + current.position().y()
                        );
                    }
                } else if (current.type() == Type.IN_BETWEEN) {
                    Position first = positions.get(current.from().get(0));
                    Position second = positions.get(current.from().get(1));

                    if (first != null && second != null) {
                        result = new Position(
                            (first.x() + second.x()) / 2,
                            (first.y() + second.y()) / 2
                        );
                    }
                }

                if (result != null) {
                    positions.put(current.location(), result);
                }
            }
        }

        return positions.get("SHOVEL");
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
