package ir;

import java.util.*;
import ir.LivenessDfa.Result;
import temp.Temp;
import temp.TempFactory;

public final class Ra {

    private static final int K = 10;

    public class Node {
        private Temp t = null;
        private int id = -1;               // original temp serial 
        private int num_neighbors = 0;
        private int register_id = -1;

        private boolean removed = false;

        private HashSet<Node> neighbors = new HashSet<>();

        Node(int id) {
            this.id = id;
            this.t = tf.getTemp(id);
        }

        void refreshDegree() {
            int deg = 0;
            for (Node n : neighbors) {
                if (!n.removed) deg++;
            }
            this.num_neighbors = deg;
        }
    }

    private final List<Node> nodes = new ArrayList<>();

    // points to node with minimal degree
    private final PriorityQueue<Node> heap_min = new PriorityQueue<>(
        (a, b) -> Integer.compare(a.num_neighbors, b.num_neighbors)
    );

    // points to node with maximal degree
    private final PriorityQueue<Node> heap_max = new PriorityQueue<>(
        (a, b) -> Integer.compare(b.num_neighbors, a.num_neighbors)
    );

    private final TempFactory tf = TempFactory.getInstance();
    private final int amountOfTemps = tf.getAmount();

    public Ra() {
        for (int i = 0; i < amountOfTemps; i++) {
            nodes.add(new Node(i));
        }
    }


    public void allocate(Result r){
        createGraph(r);
        Stack<Node> stack = createStack();
        allocateRegisters(stack);
    }
    

    public void createGraph(Result r) {
        if (r == null || r.out == null) return;

        // Reset graph state 
        heap_min.clear();
        heap_max.clear();
        for (Node node : nodes) {
            node.register_id = -1;
            node.removed = false;
            node.neighbors.clear();
            node.num_neighbors = 0;
        }

        // Build interference graph as clique on each liveness OUT set
        for (LivenessDfa.State set : r.out) {
            if (set == null || set.liveTemps == null || set.liveTemps.isEmpty()) continue;

            List<Temp> live = new ArrayList<>(set.liveTemps);

            for (int i = 0; i < live.size(); i++) {
                Temp ti = live.get(i);
                int idi = ti.getSerialNumber();
                if (idi < 0 || idi >= nodes.size()) continue;

                Node ni = nodes.get(idi);
                ni.t = ti;

                for (int j = i + 1; j < live.size(); j++) {
                    Temp tj = live.get(j);
                    int idj = tj.getSerialNumber();
                    if (idj < 0 || idj >= nodes.size()) continue;

                    Node nj = nodes.get(idj);
                    nj.t = tj;

                    // undirected edge
                    if (ni != nj) {
                        ni.neighbors.add(nj);
                        nj.neighbors.add(ni);
                    }
                }
            }
        }

        // Initialize heaps
        for (Node node : nodes) {
            
            node.refreshDegree();
            heap_min.add(node);
            heap_max.add(node);
            
        }
    }

    public Stack<Node> createStack() {
        Stack<Node> stack = new Stack<>();

        while (!heap_min.isEmpty()) {
            Node node = heap_min.peek();
            if (node == null) break;

            if (node.num_neighbors < K) {
                heap_min.poll();
                heap_max.remove(node);
            } else {
                node = heap_max.poll();
                if (node != null) {
                    heap_min.remove(node);
                }
            }

            if (node == null) break;
            if (node.removed) continue;

            node.removed = true;
            stack.push(node);

            fixHeapAfterRemoving(node);
        }

        return stack;
    }

    private void fixHeapAfterRemoving(Node removedNode) {
        for (Node neighbor : removedNode.neighbors) {
            if (neighbor.removed) continue;

            // update degree and reheapify
            heap_min.remove(neighbor);
            heap_max.remove(neighbor);

            neighbor.refreshDegree();

            heap_min.add(neighbor);
            heap_max.add(neighbor);
        }
    }

    public void allocateRegisters(Stack<Node> stack) {
        while (!stack.empty()) {
            Node node = stack.pop();

            // Compute available colors fresh from already-colored neighbors
            boolean[] used = new boolean[K];
            for (Node nei : node.neighbors) {
                if (nei.register_id >= 0 && nei.register_id < K) {
                    used[nei.register_id] = true;
                }
            }

            int color = firstAvailableColor(used);
            if (color == -1) {
                throw new RuntimeException("Register Allocation FAILED. Need to spill");
            }

            node.register_id = color;

            node.t.serial = color;
        }
    }

    private int firstAvailableColor(boolean[] used) {
        for (int i = 0; i < K; i++) {
            if (!used[i]) return i;
        }
        return -1;
    }
}