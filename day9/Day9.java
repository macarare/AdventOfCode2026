package day9;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import library.FileOpener;
import library.PrintingFormats;

public class Day9 {

    private static char[][] board;
    private static final String CONNECT_UP = ".F7|", CONNECT_DOWN = ".JL|", CONNECT_RIGHT = ".-J7", CONNECT_LEFT = ".FL-";
    private static boolean isNewTraceAppearing = true;
    private static final Map<Character, Integer> printTimes = Map.of('|', 2, '-', 3, 'F', 5, '7', 7, 'L', 11, 'J', 13);

    private static void run() {
        board = FileOpener.streamOpener(9, false).stream().map(String::toCharArray).toArray(char[][]::new);

        while (isNewTraceAppearing) {
            isNewTraceAppearing = false;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[i].length; j++) {
                    if (board[i][j] == '.') {
                        board[i][j] = getTraceFromNeighbors(getNeighbors(i, j));
                    }
                }
            }
            // System.out.println("------------");
        }
        
        // PrintingFormats.printBoardHorizontal(board);
        System.out.println(getPrintTime());
    }

    private static Long getPrintTime() {
        long sum = 0;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] != '.' && board[i][j] != '#') {
                    sum += (1 + i + j * 1000) * printTimes.get(board[i][j]);
                }
            }
        }
        return sum;
    }

    private static String getNeighbors(int i, int j) {

        ArrayList<Character> neighbors = new ArrayList<>();

        if (i - 1 >= 0 && CONNECT_UP.contains(Character.toString(board[i - 1][j]))) {
            if (board[i - 1][j] == '.') {
                neighbors.add('2');
            } else {
                neighbors.add('1');
            }
        } else {
            neighbors.add('0');
        }

        if (j - 1 >= 0 && CONNECT_LEFT.contains(Character.toString(board[i][j - 1]))) {
            if (board[i][j - 1] == '.') {
                neighbors.add('2');
            } else {
                neighbors.add('1');
            }
        } else {
            neighbors.add('0');
        }

        if (i + 1 < board.length && CONNECT_DOWN.contains(Character.toString(board[i + 1][j]))) {
            if (board[i + 1][j] == '.') {
                neighbors.add('2');
            } else {
                neighbors.add('1');
            }
        } else {
            neighbors.add('0');
        }

        if (j + 1 < board[i].length && CONNECT_RIGHT.contains(Character.toString(board[i][j + 1]))) {
            if (board[i][j + 1] == '.') {
                neighbors.add('2');
            } else {
                neighbors.add('1');
            }
        } else {
            neighbors.add('0');
        }

        if(StringUtils.countMatches(neighbors.toString(), "1") == 2){
            return neighbors.toString().replaceAll("2", "0");
        }

        if(StringUtils.countMatches(neighbors.toString(), "2") == 2 && StringUtils.countMatches(neighbors.toString(), "1") == 0){
            return neighbors.toString().replaceAll("2", "1");
        }

        if(StringUtils.countMatches(neighbors.toString(), "1") == 3 || StringUtils.countMatches(neighbors.toString(), "1") == 4){
            return "-1";
        }

        if(StringUtils.countMatches(neighbors.toString(), "2") == 1 && StringUtils.countMatches(neighbors.toString(), "1") == 1){
            return neighbors.toString().replaceAll("2", "1");
        }

        return "-1";
    }


    private static char getTraceFromNeighbors(String neighbors) {
        // System.out.println(neighbors);
        switch (neighbors) {
            case "[0, 0, 1, 1]" -> {
                isNewTraceAppearing = true;
                return 'F';
            }
            case "[0, 1, 0, 1]" -> {
                isNewTraceAppearing = true;
                return '-';
            }
            case "[1, 0, 0, 1]" -> {
                isNewTraceAppearing = true;
                return 'L';
            }
            case "[1, 1, 0, 0]" -> {
                isNewTraceAppearing = true;
                return 'J';
            }
            case "[0, 1, 1, 0]" -> {
                isNewTraceAppearing = true;
                return '7';
            }
            case "[1, 0, 1, 0]" -> {
                isNewTraceAppearing = true;
                return '|';
            }
            case "-1" -> {
                return '.';
            }

            default ->
                throw new AssertionError();
        }
    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
