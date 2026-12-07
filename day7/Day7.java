package day7;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import library.FileOpener;
import library.Tuple;

public class Day7 {

    private static final HashMap<String, String> input = new HashMap<>();
    private static final HashMap<String, Tuple<Integer, Integer>> pointLocations = new HashMap<>();

    private static void run() {
        
        for (String line : FileOpener.streamOpener(7, false)) {
            String[] lineParts = line.replaceFirst(" ","/").split("/");
            input.put(lineParts[0], lineParts[1]);
            if(lineParts[1].contains("at")){
                int cordX = Integer.parseInt(lineParts[1].split(" ")[2].split(",")[0]);
                int cordY = Integer.parseInt(lineParts[1].split(" ")[2].split(",")[1]);
                pointLocations.put(lineParts[0], new Tuple<>(cordX, cordY));
            }
        }


        getPointCoordinates("GG");


        System.out.println(pointLocations.get("GG"));
    }


    private static void getPointCoordinates(String pointKey){
        String[] parts = input.get(pointKey).split(" ");
        if(input.get(pointKey).contains("from")){
            if(!pointLocations.containsKey(parts[3])){
                getPointCoordinates(parts[3]);
            }
            int cordX = pointLocations.get(parts[3]).getFirst() + Integer.valueOf(parts[1].split(",")[0]);
            int cordY = pointLocations.get(parts[3]).getSecond() + Integer.valueOf(parts[1].split(",")[1]);
            pointLocations.put(pointKey, new Tuple<>(cordX, cordY));
            return;
        }

        if(input.get(pointKey).contains("between")){
            if(!pointLocations.containsKey(parts[2])){
                getPointCoordinates(parts[2]);
            }
            if(!pointLocations.containsKey(parts[4])){
                getPointCoordinates(parts[4]);
            }

            int cordX = (pointLocations.get(parts[2]).getFirst() + pointLocations.get(parts[4]).getFirst()) / 2;
            int cordY = (pointLocations.get(parts[2]).getSecond() + pointLocations.get(parts[4]).getSecond()) / 2;
            pointLocations.put(pointKey, new Tuple<>(cordX, cordY));
        }

    }

    public static void main(String[] args) {
        Instant start = Instant.now();
        run();
        Instant end = Instant.now();
        System.out.println("Runtime: " + Duration.between(start, end).toMillis() + " ms.");
    }
}
