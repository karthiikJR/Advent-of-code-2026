import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Day1 {

    public static void main(String[] args) {
        CommonId commonId = new CommonId();

        var ans = commonId.getCommonIdAns(3);
        System.out.println("Ans Most common: " + ans.left());
        System.out.println("Ans Least common: " + ans.right());
    }
}

class CommonId {

    public Pair getCommonIdAns(int totalCommon) {
        int mostCommonMul = 1;
        int leastCommonMul = 1;
        var args = readFile();

        Map<Integer, Integer> map = new HashMap<>();
        for (int val : args) {
            map.put(val, map.getOrDefault(val, 0) + 1);
        }

        var mostCommon = map
            .entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(totalCommon)
            .toList();

        var leastCommon = map
            .entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue())
            .limit(totalCommon)
            .toList();

        for (var entry : mostCommon) {
            mostCommonMul *= entry.getKey();
        }

        for(var entry: leastCommon) {
            leastCommonMul *= entry.getKey();
        }

        return new Pair(mostCommonMul, leastCommonMul);
    }

    private int[] readFile() {
        List<Integer> values = new ArrayList<>();
        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 1/input.txt")
            )
        ) {
            String line;
            while ((line = br.readLine()) != null) {
                var num = Integer.parseInt(line.trim());
                values.add(num);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return values.stream().mapToInt(Integer::intValue).toArray();
    }
}

record Pair(Integer left, Integer right) {}
