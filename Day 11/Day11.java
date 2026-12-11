import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Day11 {

    public static void main(String[] args) {
        System.out.println("Day 11");

        Accumulator accumulator = new Accumulator();

        List<AccInstruction> instructions = accumulator.readFile();

        long result = accumulator.findLocations(instructions, 2026);

        System.out.println("Total location IDs: " + result);
    }
}

class Accumulator {

    // PART 1
    public long execute(List<AccInstruction> instructions, long acc) {
        for (AccInstruction instruction : instructions) {
            if (instruction.condition() != null) {
                if (
                    instruction.condition().equals("<") &&
                    acc >= instruction.conditionValue()
                ) {
                    continue;
                }

                if (
                    instruction.condition().equals(">") &&
                    acc <= instruction.conditionValue()
                ) {
                    continue;
                }
            }

            if (instruction.operator().equals("+")) {
                acc += instruction.value();
            } else if (instruction.accumulatorFirst()) {
                acc -= instruction.value();
            } else {
                acc = instruction.value() - acc;
            }
        }

        return acc;
    }

    // PART 2
    public long findLocations(List<AccInstruction> instructions, long target) {
        List<Range> ranges = new ArrayList<>();
        ranges.add(new Range(target, target));

        // Reverse instructions
        for (int i = instructions.size() - 1; i >= 0; i--) {
            AccInstruction instruction = instructions.get(i);

            List<Range> previousRanges = new ArrayList<>();

            for (Range range : ranges) {
                long executeMin = Long.MIN_VALUE;
                long executeMax = Long.MAX_VALUE;

                long skipMin = 1;
                long skipMax = 0;

                // Determine execution and skip conditions
                if (instruction.condition() != null) {
                    long conditionValue = instruction.conditionValue();

                    if (instruction.condition().equals("<")) {
                        executeMax = conditionValue - 1;

                        skipMin = conditionValue;
                        skipMax = Long.MAX_VALUE;
                    } else {
                        executeMin = conditionValue + 1;

                        skipMin = Long.MIN_VALUE;
                        skipMax = conditionValue;
                    }

                    // Case 1: Instruction was skipped
                    addRange(
                        previousRanges,
                        range.start(),
                        range.end(),
                        skipMin,
                        skipMax
                    );
                }

                // Case 2: Instruction was executed
                long start;
                long end;

                if (instruction.operator().equals("+")) {
                    start = range.start() - instruction.value();
                    end = range.end() - instruction.value();
                } else if (instruction.accumulatorFirst()) {
                    // acc = acc - X
                    start = range.start() + instruction.value();
                    end = range.end() + instruction.value();
                } else {
                    // acc = X - acc
                    start = instruction.value() - range.end();
                    end = instruction.value() - range.start();
                }

                addRange(previousRanges, start, end, executeMin, executeMax);
            }

            ranges = mergeRanges(previousRanges);
        }

        // Count all possible location IDs
        long count = 0;

        for (Range range : ranges) {
            count += range.end() - range.start() + 1;
        }

        return count;
    }

    private void addRange(
        List<Range> ranges,
        long start,
        long end,
        long min,
        long max
    ) {
        long clippedStart = Math.max(start, min);
        long clippedEnd = Math.min(end, max);

        if (clippedStart <= clippedEnd) {
            ranges.add(new Range(clippedStart, clippedEnd));
        }
    }

    private List<Range> mergeRanges(List<Range> ranges) {
        if (ranges.isEmpty()) return ranges;

        ranges.sort(Comparator.comparingLong(Range::start));

        List<Range> merged = new ArrayList<>();

        Range current = ranges.get(0);

        for (int i = 1; i < ranges.size(); i++) {
            Range next = ranges.get(i);

            if (
                next.start() <= current.end() ||
                (current.end() != Long.MAX_VALUE &&
                    next.start() == current.end() + 1)
            ) {
                current = new Range(
                    current.start(),
                    Math.max(current.end(), next.end())
                );
            } else {
                merged.add(current);
                current = next;
            }
        }

        merged.add(current);

        return merged;
    }

    public List<AccInstruction> readFile() {
        List<AccInstruction> instructions = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 11/input.txt")
            )
        ) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) continue;

                String[] parts = line.split(" ");

                String operator = parts[3];

                boolean accumulatorFirst = parts[2].equals("acc");

                long value = Long.parseLong(
                    accumulatorFirst ? parts[4] : parts[2]
                );

                String condition = null;
                long conditionValue = 0;

                if (parts.length > 5) {
                    condition = parts[7];
                    conditionValue = Long.parseLong(parts[8]);
                }

                instructions.add(
                    new AccInstruction(
                        operator,
                        value,
                        accumulatorFirst,
                        condition,
                        conditionValue
                    )
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return instructions;
    }
}

record AccInstruction(
    String operator,
    long value,
    boolean accumulatorFirst,
    String condition,
    long conditionValue
) {}

record Range(long start, long end) {}
