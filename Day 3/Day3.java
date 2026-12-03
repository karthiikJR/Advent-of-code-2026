import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

class Day3 {

    public static void main(String[] args) {
        var square = new Square();
        var gridList = square.readFile();
        for(var grid: gridList) {
            var totalSquares = square.findNumberOfSquares(grid);
            System.out.println("Grid:");
            for (char[] row : grid) {
                System.out.println(row);
            }
            System.out.println("Total squares: " + totalSquares);
        }
    }
}

class Square {

    public int findNumberOfSquares(List<char[]> grid) {
        var totalSquares = 0;

        List<PosPair> positions = new ArrayList<>();

        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).length; col++) {
                if (grid.get(row)[col] == '#') {
                    positions.add(new PosPair(row, col));
                }
            }
        }

        for (int i = 0; i < positions.size(); i++) {
            for (int j = i + 1; j < positions.size(); j++) {

                var first = positions.get(i);
                var second = positions.get(j);

                var rowDiff = second.row() - first.row();
                var colDiff = second.col() - first.col();

                var otherRowDiff = -colDiff;
                var otherColDiff = rowDiff;

                var midRow = first.row() + second.row();
                var midCol = first.col() + second.col();

                var thirdRowNumerator = midRow + otherRowDiff;
                var thirdColNumerator = midCol + otherColDiff;

                var fourthRowNumerator = midRow - otherRowDiff;
                var fourthColNumerator = midCol - otherColDiff;

                if (thirdRowNumerator % 2 != 0 ||
                    thirdColNumerator % 2 != 0 ||
                    fourthRowNumerator % 2 != 0 ||
                    fourthColNumerator % 2 != 0) {
                    continue;
                }

                var thirdRow = thirdRowNumerator / 2;
                var thirdCol = thirdColNumerator / 2;

                var fourthRow = fourthRowNumerator / 2;
                var fourthCol = fourthColNumerator / 2;

                if (thirdRow < 0 || thirdRow >= grid.size() ||
                    fourthRow < 0 || fourthRow >= grid.size() ||
                    thirdCol < 0 || thirdCol >= grid.get(thirdRow).length ||
                    fourthCol < 0 || fourthCol >= grid.get(fourthRow).length) {
                    continue;
                }

                if (grid.get(thirdRow)[thirdCol] == '#' &&
                    grid.get(fourthRow)[fourthCol] == '#') {
                    totalSquares++;
                }
            }
        }

        return totalSquares / 2;
    }

    public List<List<char[]>> readFile() {
        List<List<char[]>> charList = new ArrayList<>();
        try (
            BufferedReader br = new BufferedReader(
                new FileReader("Advent of code 2026/Day 3/input.txt")
            )
        ) {
            String line;
            List<char[]> grid = new ArrayList<>();
            while ((line = br.readLine()) != null) {
                if (!line.trim().equals("-")) {
                    grid.add(line.trim().toCharArray());
                } else {
                    charList.add(grid);
                    grid = new ArrayList<>();
                }
            }
            if (!grid.isEmpty()) {
                charList.add(grid);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return charList;
    }
}

record PosPair(int row, int col) {}
