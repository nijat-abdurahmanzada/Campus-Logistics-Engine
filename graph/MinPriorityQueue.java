package graph;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class MinPriorityQueue {
    public static class Node {
        private final String vertex;
        private final int distance;

        public Node(String vertex, int distance) {
            this.vertex = vertex;
            this.distance = distance;
        }

        public String getVertex() {
            return vertex;
        }

        public int getDistance() {
            return distance;
        }
    }

    private final List<Node> heap = new ArrayList<>();

    public void insert(Node node) {
        if (node == null)
            throw new IllegalArgumentException();

        heap.add(node);
        heapifyUp(heap.size() - 1);
    }

    private void heapifyUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            int parentDistance = heap.get(parent).getDistance();
            int indexDistance = heap.get(index).getDistance();

            if (parentDistance > indexDistance) {
                Node temp = heap.get(parent);
                heap.set(parent, heap.get(index));
                heap.set(index, temp);
                index = parent;
            } else
                break;
        }
    }

    public Node extractMin() {
        if (heap.isEmpty())
            throw new NoSuchElementException();

        Node root = heap.get(0);
        Node last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }
        return root;
    }

    private void heapifyDown(int index) {

        while (index < heap.size()) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;
            Node root = heap.get(index);

            if (left < heap.size() && heap.get(left).getDistance() < heap.get(smallest).getDistance()) {
                smallest = left;
            }
            if (right < heap.size() && heap.get(right).getDistance() < heap.get(smallest).getDistance()) {
                smallest = right;
            }

            if (smallest == index)
                break;

            heap.set(index, heap.get(smallest));
            heap.set(smallest, root);
            index = smallest;
        }
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }
}
