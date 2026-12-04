import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

class Day4 {

    public static void main(String[] args) {
        Instruction instruction = new Instruction();
        var input = instruction.readFile();
        var total = 0;
        System.out.println("Day 4: ");
        for (String i : input) {
            var ans = instruction.totalInstructions(i);
            total += ans;
            System.out.println(ans);
        }

        System.out.println("Total: " + total);

        System.out.println("-----------------");

        var singleStringInput = instruction.readFileAsString();
        var totalForSingleStr = instruction.totalInstructions(
            singleStringInput
        );

        System.out.println("Total for single line: " + totalForSingleStr);
    }
}

class Instruction {

    public int totalInstructions(String input) {
        return hasSequence(input).value();
    }

    private Res hasSequence(String input) {
        if (input.isEmpty()) {
            return new Res(true, 0);
        }

        for (int i = 1; i <= input.length(); i++) {
            if (isSequence(input, i)) {
                return new Res(true, i);
            }
        }

        return new Res(false, input.length());
    }

    private boolean isSequence(String seq, int patternLength) {
        char[] pattern = new char[patternLength];

        for (int i = 0; i < seq.length(); i++) {
            char current = seq.charAt(i);

            if (current == '?') {
                continue;
            }

            int patternIdx = i % patternLength;

            if (pattern[patternIdx] == '\0') {
                pattern[patternIdx] = current;
            } else if (pattern[patternIdx] != current) {
                return false;
            }
        }

        return true;
    }

    public String readFileAsString() {
        StringBuilder barcode = new StringBuilder();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 4/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                barcode.append(line.trim());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return barcode.toString();
    }

    public String[] readFile() {
        List<String> values = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 4/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    values.add(line.trim());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return values.toArray(new String[0]);
    }

    record Res(boolean success, int value) {}
}
