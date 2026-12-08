import java.io.BufferedReader;
import java.io.FileReader;

class Day8 {

    public static void main(String[] args) {
        System.out.println("Day 8");
        Password password = new Password();

        var passFile = password.readFile();
        System.out.println("File: " + passFile);

        var result = password.getPassword(passFile);
        System.out.println("Password: " + result);
    }
}

class Password {

    private long lengthAfter(long step, int seedLength) {
        return seedLength + step * (step + 1) / 2;
    }

    private long findStep(long index, int seedLength) {
        long low = 0;
        long high = 1;

        while (lengthAfter(high, seedLength) <= index) {
            high *= 2;
        }

        while (low < high) {
            long mid = low + (high - low) / 2;

            if (lengthAfter(mid, seedLength) > index) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }

        return low;
    }

    public char getChar(long index, String seed) {

        while (index >= seed.length()) {

            long step = findStep(index, seed.length());

            long previousLength =
                lengthAfter(step - 1, seed.length());

            long positionInBlock = index - previousLength;

            index = 2 * step - 2 - positionInBlock;
        }

        return seed.charAt((int) index);
    }

    public String getPassword(PasswordFile file) {

        long start = file.passwordStart()
            + 100_000_000_000_000L;

        StringBuilder password = new StringBuilder();

        for (int i = 0; i < file.passwordLength(); i++) {
            password.append(getChar(start - 1 + i, file.seed()));
        }

        return password.toString();
    }

    public PasswordFile readFile() {
        String seed = "";
        int start = 0;
        int len = 0;
        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 8/input.txt")
            )
        ) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("Seed")) {
                    seed = line.split(": ")[1];
                } else if (line.contains("Password start")) {
                    start = Integer.parseInt(line.split(": ")[1]);
                } else if (line.contains("Password length")) {
                    len = Integer.parseInt(line.split(": ")[1]);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new PasswordFile(seed, start, len);
    }
}

record PasswordFile(String seed, long passwordStart, int passwordLength) {
    @Override
    public final String toString() {
        return (
            "{seed: " +
            seed() +
            ", Password start: " +
            passwordStart() +
            ", Password length: " +
            passwordLength() +
            "}"
        );
    }
}
