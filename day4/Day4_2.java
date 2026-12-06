package day4;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

import library.FileOpener;

public class Day4_2 {

    private static long minBarcodeSequence = Long.MAX_VALUE;

    private static void run() {
        ArrayList<String> input = FileOpener.streamOpener(4, true);

        HashSet<Character> barCodeColors = new HashSet<>();
        String line = "";
        for (var inputLine : input) {
            line += inputLine;
        }

        for (char c : line.toCharArray()) {
            if (c != '?') {
                barCodeColors.add(c);
            }
        }
        // System.out.println(barCodeColors);
        getPossibleBarCodes(barCodeColors, line);

        // System.out.println(input);
        System.out.println(minBarcodeSequence);
    }

    private static void getPossibleBarCodes(HashSet<Character> barCodeColors, String line) {
        if (line.contains("?")) {
            for (char c : barCodeColors) {
                getPossibleBarCodes(barCodeColors, line.replaceFirst("\\?", Character.toString(c)));
            }
        } else {
            int barcodeSequence = getBarcodeSequence(line);
            if (barcodeSequence < 1) return;
            if (barcodeSequence < minBarcodeSequence) minBarcodeSequence = barcodeSequence;
            // System.out.println(barcodeSequence);
        }
    }

    private static int getBarcodeSequence(String barCode) {
        int sequenceLenght;
        for (sequenceLenght = 1; sequenceLenght < barCode.length()/2; sequenceLenght++) {
            String sequence = barCode.substring(0, sequenceLenght);
            if (isValid(sequence, barCode)) {
                return sequenceLenght;
            }
        }
        return sequenceLenght;
    }

    private static boolean isValid(String sequence, String barCode) {
        int sequenceLenght = sequence.length();
        for (int i = sequenceLenght; i < barCode.length()/2; i += sequenceLenght) {
            if (i + sequenceLenght > barCode.length()) {
                for (int j = 0; j < barCode.substring(i).length(); j++) {
                    if (barCode.substring(i).charAt(j) != sequence.charAt(j)) {
                        return false;
                    }
                }
                return true;
            }
            if (!barCode.substring(i, i + sequenceLenght).equals(sequence)) {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
