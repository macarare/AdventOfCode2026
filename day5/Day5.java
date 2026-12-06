package day5;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;

import library.FileOpener;

public class Day5 {

    private static HashSet<Long> buttonCombinations = new HashSet<>();

    private static void run() {
        String[] input = FileOpener.streamOpener(5, false).get(0).split(" ");

        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < input.length; j++) {
                for (int k = 0; k < input.length; k++) {
                    // System.out.println(input[i] + " " + input[j]);
                    getCombinationValue(input[i], input[j], input[k]);
                }
            }
        }

        // ArrayList<Long> aux = new ArrayList<>(buttonCombinations);
        // aux.sort(Comparator.naturalOrder());
        long res = 0;
        for (var num : buttonCombinations) {
            res += num;
        }
        System.out.println(res);
    }

    private static void getCombinationValue(String button1, String button2, String button3) {
        if (button1.contains("/") || button1.contains("*") || button1.contains("oct") || button1.contains("bksp"))
            return;


        long res = calculateButton((long)0, button1);
        res = calculateButton(res, button2);
        res = calculateButton(res, button3);

        // System.out.println(button1 + " " + button2 + " " + button3 + "      ---       " + res);
        buttonCombinations.add(res);
    }

    private static Long calculateButton(Long currentValue, String buttonPressed) {
        if (buttonPressed.contains("bksp")) {
            String value = currentValue.toString();
            if (value.length() <= 1)
                return (long) 0;
            return Long.parseLong(value.substring(0, value.length() - 1));
        }
        if (buttonPressed.contains("oct")) {
            return Long.parseLong(Long.toOctalString(currentValue));
        }
        if (buttonPressed.contains("->")) {
            return Long.parseLong(currentValue.toString().replace(buttonPressed.charAt(1), buttonPressed.charAt(4)));
        }
        if (buttonPressed.contains("/")) {
            return currentValue / Character.getNumericValue(buttonPressed.charAt(2));
        }
        if (buttonPressed.contains("*")) {
            return currentValue * Character.getNumericValue(buttonPressed.charAt(2));
        }

        return Long.parseLong(currentValue + "" + buttonPressed.charAt(1));
    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}