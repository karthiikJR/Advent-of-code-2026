import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

class Day5 {

    public static void main(String[] args) {
        Microwave microwave = new Microwave();

        List<Button> buttons = microwave.readFile();

        Set<Long> results = microwave.getReachableNumbers(buttons);

        long sum = results.stream().mapToLong(Long::longValue).sum();

        System.out.println("Sum: " + sum);
    }
}

class Microwave {

    public List<Button> readFile() {
        List<Button> buttons = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 5/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                for (String token : line.trim().split(" ")) {
                    String value = token.substring(1, token.length() - 1);

                    if (value.startsWith("*")) {
                        buttons.add(new Button(value.substring(1), "MULTIPLY"));
                    } else if (value.startsWith("/")) {
                        buttons.add(new Button(value.substring(1), "DIVIDE"));
                    } else if (value.contains("->")) {
                        buttons.add(new Button(value, "REPLACE"));
                    } else if (value.equals("oct")) {
                        buttons.add(new Button("", "OCT"));
                    } else if (value.equals("bksp")) {
                        buttons.add(new Button("", "BACKSPACE"));
                    } else {
                        buttons.add(new Button(value, "ADD"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return buttons;
    }

    public Set<Long> getReachableNumbers(List<Button> buttons) {

        Set<Long> visited = new HashSet<>();
        Queue<Long> queue = new ArrayDeque<>();

        visited.add(0L);
        queue.add(0L);

        while (!queue.isEmpty()) {

            long number = queue.poll();

            for (Button button : buttons) {

                long result = button.apply(number);
                if (result > 9999) {
                    result = number;
                }

                if (visited.add(result)) {
                    queue.add(result);
                }
            }
        }

        return visited;
    }
}

record Button(String input, String type) {
    public long apply(long number) {
        return switch (type) {
            case "ADD" -> {
                if (number == 0) {
                    yield Long.parseLong(input);
                }

                yield Long.parseLong(number + input);
            }
            case "MULTIPLY" -> number * Long.parseLong(input);
            case "DIVIDE" -> number / Long.parseLong(input);
            case "REPLACE" -> {
                String[] parts = input.split("->");

                yield Long.parseLong(
                    String.valueOf(number).replace(parts[0], parts[1])
                );
            }
            case "OCT" -> Long.parseLong(Long.toOctalString(number));
            case "BACKSPACE" -> number / 10;
            default -> throw new IllegalArgumentException(
                "Unknown button type: " + type
            );
        };
    }
}
