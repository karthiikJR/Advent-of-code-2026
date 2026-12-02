import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class Day2 {

    public static void main(String[] args) {
        var waypoint = new Waypoint();

        var inputs = waypoint.readFile();

        for (String input : inputs) {
            var res = waypoint.calcDistance(input);
            System.out.println("Day 2 result: String: '" + input + "', Ans: " + res);
        }
    }
}

class Waypoint {

    private Map<Character, Integer> waypoints = new HashMap<>(
        Map.of('r', 0, 'o', 1, 'y', 2, 'g', 3, 'b', 4, 'v', 5)
    );

    public int calcDistance(String unsorted) {
        int total = 0;
        var startPoint = 'r';

        Comparator<Character> customSort = Comparator.comparingInt(c -> {
            Integer waypointStop = waypoints.get(c);
            return waypointStop == 0 ? -6 : -waypointStop;
        });

        var input = unsorted
            .chars()
            .mapToObj(c -> (char) c)
            .sorted(customSort)
            .map(String::valueOf)
            .collect(Collectors.joining());

        for (char c : input.toCharArray()) {

            var start = waypoints.get(startPoint);
            var end = waypoints.get(c);

            var distance = end - start;
            if (distance > 0) {
                total += distance;
            } else {
                total += 6 + distance;
            }
            startPoint = c;
        }

        return total;
    }

    public String[] readFile() {
        List<String> values = new ArrayList<>();
        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 2/input.txt")
            )
        ) {
            String line;
            while ((line = br.readLine()) != null) {
                values.add(line.trim());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return values.stream().toArray(String[]::new);
    }
}
