import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    int V;
    int E;
    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] weight;
    int[] chargeCost;

    public void solution() throws IOException {
        init();
        long answer = getMinCost();
        System.out.println(answer);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

        V = Integer.parseInt(st.nextToken());
        E = Integer.parseInt(st.nextToken());

        head = new int[V + 1];
        Arrays.fill(head, -1);
        next = new int[2 * E];
        to = new int[2 * E];
        weight = new int[2 * E];
        chargeCost = new int[V + 1];

        st = new StringTokenizer(br.readLine().trim(), " ");
        for (int i = 1; i <= V; i++) {
            chargeCost[i] = Integer.parseInt(st.nextToken());
        }

        for (int i = 0; i < E; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());
            int weight = Integer.parseInt(st.nextToken());

            addEdge(node1, node2, weight);
            addEdge(node2, node1, weight);
        }
    }

    private void addEdge(int from, int to, int weight) {
        this.to[edgeCount] = to;
        this.weight[edgeCount] = weight;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private long getMinCost() {
        int[] minPrices = new int[V + 1];
        Arrays.fill(minPrices, Integer.MAX_VALUE);

        Queue<State> queue = new PriorityQueue<>();
        queue.offer(new State(1, chargeCost[1], 0L));

        while (!queue.isEmpty()) {
            State state = queue.poll();
            int node = state.node;
            int minPrice = state.minPrice;
            long costSum = state.costSum;

            if(minPrices[node] <= minPrice) {
                continue;
            }

            minPrices[node] = minPrice;

            if (node == V) {
                return costSum;
            }

            for (int edgeIdx = head[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                int weight = this.weight[edgeIdx];

                long nextCostSum = costSum + (long)weight * minPrice;
                int nextMinPrice = Math.min(minPrice, chargeCost[nextNode]);

                if(minPrices[nextNode] <= nextMinPrice) {
                    continue;
                }
                
                queue.offer(new State(nextNode, nextMinPrice, nextCostSum));
            }
        }

        return -1L;
    }

    static class State implements Comparable<State> {
        int node;
        int minPrice;
        long costSum;

        State(int node, int minPrice, long costSum) {
            this.node = node;
            this.minPrice = minPrice;
            this.costSum = costSum;
        }

        @Override
        public int compareTo(State o) {
            if (this.costSum == o.costSum) {
                return Integer.compare(this.minPrice, o.minPrice);
            }
            return Long.compare(this.costSum, o.costSum);
        }
    }
}