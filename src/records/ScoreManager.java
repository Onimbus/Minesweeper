package records;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ScoreManager {
    private static final String FILE = "records.txt";
    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    public static class Record implements Comparable<Record> {
        String name; int seconds; String difficulty; String date;
        public Record(String name, int seconds, String difficulty, String date) {
            this.name = name; this.seconds = seconds;
            this.difficulty = difficulty; this.date = date;
        }
        @Override public int compareTo(Record o) { return Integer.compare(seconds, o.seconds); }
        @Override public String toString() { return name + " — " + seconds + "с — " + difficulty + " — " + date; }
    }

    public static void addRecord(String name, int seconds, String difficulty) {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(FILE),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(name + ";" + seconds + ";" + difficulty + ";" +
                    FMT.format(new Date()) + "\n");
        } catch (IOException e) { e.printStackTrace(); }
    }

    /** Топ-10 для конкретной сложности. */
    public static List<Record> getTop10(String difficulty) {
        List<Record> list = new ArrayList<>();
        Path p = Paths.get(FILE);
        if (!Files.exists(p)) return list;
        try {
            for (String line : Files.readAllLines(p)) {
                String[] parts = line.split(";");
                if (parts.length == 4 && parts[2].equals(difficulty))
                    list.add(new Record(parts[0], Integer.parseInt(parts[1]), parts[2], parts[3]));
            }
        } catch (IOException e) { e.printStackTrace(); }
        Collections.sort(list);
        return list.size() > 10 ? list.subList(0, 10) : list;
    }
}