import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class Day4 {

    public static void main(String[] args) {
        Instruction instruction = new Instruction();
        var input = instruction.readFile();
        System.out.println("Day 4: ");
        for (String i : input) {
            var ans = instruction.totalInstructions(i);
            System.out.println(ans);
        }
    }
}

class Instruction {

    public int totalInstructions(String input) {
        var res = hasSequence(input);
        System.out.println(
            "Result: {'success': " +
                res.success() +
                ", value: ' " +
                res.value() +
                "'}"
        );
        return res.value();
    }

    private Res hasSequence(String input) {
        boolean hasQuesMark = input.indexOf('?') != -1;

        if (hasQuesMark) return new Res(false, 0);

        Res res = null;
        for (int i = 0; i < input.length(); i++) {
            System.out.println("sub: " + input.substring(0, i + 1));
            var isSeq = isSequence(input.substring(0, i + 1), input);
            if (isSeq) {
                res = new Res(true, i + 1);
                break;
            }
        }

        return res;
    }

    private boolean isSequence(String subSeq, String seq) {
        System.out.println("Sub seq: " + subSeq + " Seq: " + seq);
        var seqList = subString(seq, subSeq.length());
        for (var sub : seqList) {
            if (sub.length() == subSeq.length()) {
                if (!sub.equals(subSeq)) return false;
            } else {
                int subIdx = 0,
                    seqIdx = 0;
                while (subIdx < sub.length() && seqIdx < subSeq.length()) {
                    if (
                        !Objects.equals(
                            sub.charAt(subIdx),
                            subSeq.charAt(seqIdx)
                        )
                    ) return false;

                    subIdx++;
                    seqIdx++;
                }
            }
        }
        return true;
    }

    private List<String> subString(String str, int chunkSize) {
        List<String> sub = new ArrayList<>();
        int lastIdx = 0;

        for (int i = 0; i < str.length(); i = i + chunkSize) {
            lastIdx = i;
            if (i + chunkSize < str.length()) sub.add(
                str.substring(i, i + chunkSize)
            );
            // System.out.println(str.substring(i, i + chunkSize));
        }

        if (lastIdx < str.length()) {
            sub.add(str.substring(lastIdx));
        }

        return sub;
    }

    public String[] readFile() {
        List<String> values = new ArrayList<>();
        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 4/example.txt")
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

    record Res(boolean success, int value) {}
}
