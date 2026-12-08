package day8;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import library.FileOpener;

public class Day8 {
    
    private static String password = "";
    private static int start, length;

    private static void run() {
        ArrayList<String> input = FileOpener.streamOpener(8, false);

        password = input.get(0).split(" ")[1];
        start = Integer.parseInt(input.get(1).split(" ")[2]);
        length = Integer.parseInt(input.get(2).split(" ")[2]);

        // System.out.println(start + " " + length);


        int step = 1;
        while (password.length() < start+length) {
            extendPassword(step);
            step++;
        }

        

        System.out.println(password.substring(start-1, start+length-1));
        // System.out.println(password);
    }


    private static void extendPassword(int step){
        char[] stepChars = password.substring(step-1,(step-1)+step).toCharArray();

        for(int i = stepChars.length-1; i >= 0; i--){
            password += stepChars[i];
        }
    }




    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
