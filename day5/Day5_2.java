package day5;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;

import library.FileOpener;

public class Day5_2 {

    private static HashSet<Long> buttonCombinations = new HashSet<>();

    private static void run() {
        String[] input = FileOpener.streamOpener(5, false).get(0).split(" ");

        for (int i = 0; i < input.length; i++) {
            if (input[i].contains("/") || input[i].contains("*") || input[i].contains("oct") || input[i].contains("bksp"))
                continue;
            calculateButton((long) 0, input[i]);
        }


        HashSet<Long> currentCombinations = new HashSet<>();
        while(currentCombinations.size() != buttonCombinations.size()){
            currentCombinations = new HashSet<>(buttonCombinations);
            for(long combination : currentCombinations){
                for(int j = 0; j < input.length; j++){
                    calculateButton(combination, input[j]);
                }
            }
        }

        long res = 0;
        for (var num : buttonCombinations) {
            res += num;
        }
        System.out.println(res);
    }

    private static void calculateButton(Long currentValue, String buttonPressed) {
        long res = -1;
        if (buttonPressed.contains("bksp")) {
            String value = currentValue.toString();
            if (value.length() <= 1)
                return;
            res = Long.parseLong(value.substring(0, value.length() - 1));
        }
        if (buttonPressed.contains("oct")) {
            // System.out.println(currentValue);
            res = Long.parseLong(Long.toOctalString(currentValue));
        }
        if (buttonPressed.contains("->")) {
            res = Long.parseLong(currentValue.toString().replace(buttonPressed.charAt(1), buttonPressed.charAt(4)));
        }
        if (buttonPressed.contains("/")) {
            res = currentValue / Character.getNumericValue(buttonPressed.charAt(2));
        }
        if (buttonPressed.contains("*")) {
            res = currentValue * Character.getNumericValue(buttonPressed.charAt(2));
        }

        if(res == -1){
            res = Long.parseLong(currentValue + "" + buttonPressed.charAt(1));
        }

        if(Long.toString(res).length() > 4){
            return;
        }
        buttonCombinations.add(res);
    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}