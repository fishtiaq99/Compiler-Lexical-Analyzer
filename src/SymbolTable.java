import java.util.*;

public class SymbolTable {

    private static class Entry {
        String name;
        int firstLine;
        int count;

        Entry(String name, int line) {
            this.name = name;
            this.firstLine = line;
            this.count = 1;
        }
    }

    private Map<String, Entry> table = new LinkedHashMap<>();

    public void add(String identifier, int line) {

        if (table.containsKey(identifier)) {
            table.get(identifier).count++;
        } else {
            table.put(identifier, new Entry(identifier, line));
        }
    }

    public void print() {

        System.out.println("Identifier\tFirst Line\tFrequency");

        for (Entry e : table.values()) {
            System.out.println(
                    e.name + "\t\t" +
                            e.firstLine + "\t\t" +
                            e.count);
        }
    }
}
