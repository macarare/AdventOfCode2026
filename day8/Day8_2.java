package day8;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import library.FileOpener;

public class Day8_2 {
    
    private static String password = "";
    private static int start, length;

    private static void run() {
        ArrayList<String> input = FileOpener.streamOpener(8, false);

        password = input.get(0).split(" ")[1];
        start = Integer.parseInt(input.get(1).split(" ")[2]);
        length = Integer.parseInt(input.get(2).split(" ")[2]);

        // System.out.println(start + " " + length);


        long offset = 100000000000000L;
        StringBuilder result = new StringBuilder();
        for (long p = start - 1 + offset; p < start - 1 + offset + length; p++) {
            result.append(charAt(p));
        }
        System.out.println(result);
        // System.out.println(password);
    }


    // Character at position p of the infinitely extended password, without building it.
    // Step s appends the reverse of password[s-1 .. 2s-2], so appended char j is password[2s-2-j].
    private static char charAt(long p) {
        long base = password.length();
        while (p >= base) {
            long s = (long) ((Math.sqrt(1 + 8.0 * (p - base + 1)) - 1) / 2);
            while (base + s * (s + 1) / 2 <= p) s++;
            while (s > 1 && base + (s - 1) * s / 2 > p) s--;
            long j = p - (base + (s - 1) * s / 2);
            p = 2 * s - 2 - j;
        }
        return password.charAt((int) p);
    }
    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
