
package structures;

import java.util.ArrayList;
import java.util.List;

public class AuditLog {

    private static class Node {
        private final Entry entry;
        private Node previous;
        private Node next;

        public Node(Entry entry) {
            this.entry = entry;
            this.previous = null;
            this.next = null;
        }
    }
 
    public static class Entry {
        private final int eventNumber;
        private final String description;

        public Entry(int eventNumber, String description) {
            this.eventNumber = eventNumber;
            this.description = description;
        }

        public int getEventNumber() {
            return eventNumber;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return "#" + eventNumber + " - " + description;
        }
    }

    private Node head;
    private Node tail;

    private int nextEventNumber = 1;
    private int size = 0;

    public Entry append(String description) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description cannot be null or blank.");
        }

        Entry entry = new Entry(nextEventNumber, description);
        Node newNode = new Node(entry);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.previous = tail;
            tail.next = newNode;
            tail = newNode;
        }

        nextEventNumber++;
        size++;

        return entry;
    }

    public void displayAll() {

        if (isEmpty()) {
            System.out.println("Audit log is empty.");
            return;
        }

        Node current = head;

        while (current != null) {
            System.out.println(current.entry);
            current = current.next;
        }
    }

    public List<Entry> getAllEntries() {

        List<Entry> entries = new ArrayList<>();
        Node current = head;

        while (current != null) {
            entries.add(current.entry);
            current = current.next;
        }

        return entries;
    }

    public Entry getLastEntry() {
        if (tail == null) {
            return null;
        }

        return tail.entry;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
