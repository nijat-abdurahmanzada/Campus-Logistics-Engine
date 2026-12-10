
package structures;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import models.Vehicle;

public class DoublyLinkedList {

    private static class Node {
        private Vehicle vehicle;
        private Node next;
        private Node previous;

        public Node(Vehicle vehicle) {
            this.vehicle = vehicle;
            this.next = null;
            this.previous = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public DoublyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public boolean add(Vehicle vehicle) {
        if (vehicle == null)
            return false;

        if (contains(vehicle.getVehicleId()))
            return false;

        Node newNode = new Node(vehicle);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.previous = tail;
            tail = newNode;
        }

        size++;
        return true;
    }

    public Vehicle findById(int id) {
        Node current = head;

        while (current != null) {
            if (current.vehicle.getVehicleId() == id)
                return current.vehicle;

            current = current.next;
        }

        return null;
    }

    public boolean contains(int id) {
        return findById(id) != null;
    }

    public boolean remove(int id) {
        Node current = head;

        while (current != null) {
            if (current.vehicle.getVehicleId() == id) {

                if (current.previous != null)
                    current.previous.next = current.next;
                else
                    head = current.next;

                if (current.next != null)
                    current.next.previous = current.previous;
                else
                    tail = current.previous;

                size--;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public boolean updateStatus(int id, boolean available) {
        Vehicle vehicle = findById(id);

        if (vehicle == null)
            return false;

        vehicle.setAvailable(available);
        return true;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void displayAll() {
        if (isEmpty()) {
            System.out.println("Vehicle list is empty.");
            return;
        }

        Node current = head;

        while (current != null) {
            System.out.println(current.vehicle);
            current = current.next;
        }
    }

    public List<Vehicle> getAllVehicles() {
        Vehicle[] vehicles = new Vehicle[size];

        Node current = head;
        int index = 0;

        while (current != null) {
            vehicles[index++] = current.vehicle;
            current = current.next;
        }

        return new ArrayList<>(Arrays.asList(vehicles));
    }
}
