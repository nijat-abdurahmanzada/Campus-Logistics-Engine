import models.CampusPackage;

public class RoutineQueue {
    private class Node {
        CampusPackage data;
        Node next;

        Node(CampusPackage data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public RoutineQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    public CampusPackage peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public void enqueue(CampusPackage campusPackage) {
        Node newNode = new Node(campusPackage);
        
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public CampusPackage dequeue() {
        if (isEmpty()) {
            return null;
        }

        CampusPackage removedPackage = front.data;
        front = front.next;

        if (front == null) {
            rear = null;
        }

        size--;
        return removedPackage;
    }
    
    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("RoutineQueue is empty");
            return;
        }

        Node current = front;

        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
    }
}
