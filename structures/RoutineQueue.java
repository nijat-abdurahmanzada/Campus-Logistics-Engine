package structures;

import models.RoutineRequest;
import java.util.List;
import java.util.ArrayList;

public class RoutineQueue {
    private class Node {
        RoutineRequest data;
        Node next;

        Node(RoutineRequest data) {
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

    public RoutineRequest peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public void enqueue(RoutineRequest request) {
        if(request == null){
            throw new IllegalArgumentException("Routine request cannot be null.");
        }
        Node newNode = new Node(request);
        
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public RoutineRequest dequeue() {
        if (isEmpty()) {
            return null;
        }

        RoutineRequest removedRequest = front.data;
        front = front.next;

        if (front == null) {
            rear = null;
        }

        size--;
        return removedRequest;
    }
    
    public RoutineRequest cancel(int requestID){
        Node curr=front;
        Node prev=null;
        while(curr!=null && curr.data.getRequestId()!=requestID){
            prev=curr;
            curr=curr.next;
        }
        if(curr==null){
            return null;
        }
        size--;
        if(curr==rear){
            rear=prev;
        }
        if(curr==front){
            front=curr.next;
        } else{
            prev.next=curr.next;
        }
        return curr.data;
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

    public List<RoutineRequest> getAllInOrder(){
        List<RoutineRequest> lst=new ArrayList<>();
        Node current = front;

        while (current != null) {
            lst.add(current.data);
            current = current.next;
        }
        return lst;
    }
}
