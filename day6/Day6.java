package day6;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import library.FileOpener;

public class Day6 {

    private static HashMap<Integer, HashSet<Integer>> connections = new HashMap<>();
    private static HashMap<Integer, Integer> weights = new HashMap<>();
    private static HashSet<Integer> nextConnection = new HashSet<>();

    private static void run() {
        ArrayList<String> input = FileOpener.streamOpener(6, false);

        for (String line : input) {
            String origin = line.split("-")[0];
            for (String destination : line.split("-")[1].split(",")) {
                connections.computeIfAbsent(Integer.parseInt(origin), key -> new HashSet<>()).add(Integer.parseInt(destination));
                connections.computeIfAbsent(Integer.parseInt(destination), key -> new HashSet<>()).add(Integer.parseInt(origin));
            }
        }

        for (var connection : connections.entrySet()) {
            if (connection.getValue().size() < 3) {
                weights.put(connection.getKey(), 0);
                nextConnection.add(connection.getKey());
            }
        }

        while (nextConnection.size() > 0) {
            HashSet<Integer> aux = new HashSet<>(nextConnection);
            nextConnection = new HashSet<>();
            for (Integer origin : aux) {
                getDestinationWeights(origin);
            }
        }

        Integer maxKey = weights.isEmpty() ? null
                : Collections.max(weights.entrySet(), Map.Entry.comparingByValue()).getKey();

        System.out.println(maxKey);
    }


    private static void getDestinationWeights(int origin) {
        for (Integer destinations : connections.get(origin)) {
            if (weights.containsKey(destinations)) {
                continue;
            }
            weights.put(destinations, weights.get(origin) + 1);
            nextConnection.add(destinations);
        }

    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
