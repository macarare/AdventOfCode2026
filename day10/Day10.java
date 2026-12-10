package day10;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import library.FileOpener;
import library.PrintingFormats;
import library.Tuple;

public class Day10 {

    private static final ArrayList<char[][]> regions = new ArrayList<>();

    private static void run() {
        ArrayList<String> input = FileOpener.streamOpener(10, false);

        ArrayList<String> currentRegion = new ArrayList<>();
        for (String line : input) {
            if (line.isEmpty()) {
                regions.add(currentRegion.stream().map(String::toCharArray).toArray(char[][]::new));
                currentRegion = new ArrayList<>();
                continue;
            }
            currentRegion.add(line);
        }
        regions.add(currentRegion.stream().map(String::toCharArray).toArray(char[][]::new));


        long totalInstructions = 1;
        for(char[][] region : regions){
            int regionInstructions = 0;
            for(Tuple<Integer, Integer> robot : getRobots(region)){

                regionInstructions += getShelterInstructions(robot, region, 0);
            }
            totalInstructions *= regionInstructions;
            //System.out.println(regionInstructions);
        }

        

        // PrintingFormats.printBoardHorizontal(regions.get(1));
        // System.out.println(regions);

        System.out.println(totalInstructions);
    }

    private static int getShelterInstructions(Tuple<Integer, Integer> position, char[][] region, int instructionNumber) {
        int instructionSum = 0;
        if (region[position.getFirst()][position.getSecond()] == 'S') {
            return instructionNumber;
        }
        if (region[position.getFirst()][position.getSecond()] == '.' || region[position.getFirst()][position.getSecond()] == '@') {
            region[position.getFirst()][position.getSecond()] = 'x';
            instructionSum += getShelterInstructions(new Tuple<>(position.getFirst()+1, position.getSecond()), region, instructionNumber + 1);
            instructionSum += getShelterInstructions(new Tuple<>(position.getFirst()-1, position.getSecond()), region, instructionNumber + 1);
            instructionSum += getShelterInstructions(new Tuple<>(position.getFirst(), position.getSecond()+1), region, instructionNumber + 1);
            instructionSum += getShelterInstructions(new Tuple<>(position.getFirst(), position.getSecond()-1), region, instructionNumber + 1);
        }


        return instructionSum;
    }

    private static ArrayList<Tuple<Integer, Integer>> getRobots(char[][] region) {
        ArrayList<Tuple<Integer, Integer>> robots = new ArrayList<>();
        for (int i = 0; i < region.length; i++) {
            for (int j = 0; j < region[i].length; j++) {
                if (region[i][j] == '@') {
                    robots.add(new Tuple<Integer, Integer>(i, j));
                }
            }
        }
        return robots;
    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
