package structures;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import models.EmergencyRequest;

public class EmergencyHeap {

    private final List<EmergencyRequest> heap = new ArrayList<>();

    public void insert(EmergencyRequest request) {
        if (request == null)
            throw new IllegalArgumentException("Emergency request cannot be null.");

        heap.add(request);
        heapifyUp(heap.size() - 1);
    }

    private void heapifyUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (hasLowerPriority(parent, index)) {
                EmergencyRequest temp = heap.get(parent);
                heap.set(parent, heap.get(index));
                heap.set(index, temp);
                index = parent;
            } else
                break;
        }
    }

    public EmergencyRequest extractMax() {
        if (heap.isEmpty())
            throw new NoSuchElementException("No pending emergency requests.");

        EmergencyRequest root = heap.get(0);
        EmergencyRequest last = heap.remove(heap.size() - 1);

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
            int best = index;
            EmergencyRequest root = heap.get(index);

            if (left < heap.size() && hasLowerPriority(best, left)) {
                best = left;
            }
            if (right < heap.size() && hasLowerPriority(best, right)) {
                best = right;
            }

            if (best == index)
                break;

            heap.set(index, heap.get(best));
            heap.set(best, root);
            index = best;
        }
    }

    public EmergencyRequest remove(int removeID){
        int index=-1;
        for(int i=0;i<heap.size();++i){
            if(heap.get(i).getRequestId()==removeID){
                index=i;
                break;
            }
        }
        if(index==-1) return null;
        if(index==heap.size()-1){
            return heap.remove(heap.size()-1);
        } else{
            EmergencyRequest temp=heap.get(index);
            EmergencyRequest removed=heap.remove(heap.size()-1);
            heap.set(index, removed);
            heapifyDown(index);
            heapifyUp(index);
            return temp;
        }
    }

    public List<EmergencyRequest> getAllInPriorityOrder(){
        EmergencyHeap temp=new EmergencyHeap();
        for(EmergencyRequest element: this.heap){
            temp.heap.add(element);
        }
        List<EmergencyRequest> returned=new ArrayList<>();
        while(!temp.isEmpty()){
            returned.add(temp.extractMax());
        }
        return returned;
    }

    public EmergencyRequest peek(){
        if(heap.isEmpty()) return null;
        return heap.get(0);
    }

    private boolean hasLowerPriority(int A, int B){
        int AUrgency = -heap.get(A).getUrgency();
        int BUrgency = -heap.get(B).getUrgency();
        return (AUrgency > BUrgency || (AUrgency == BUrgency 
        && heap.get(B).getArrivalOrder() < heap.get(A).getArrivalOrder()));

    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }
}
