import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    int N;
    int M;
    int E;

    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] weight;
    int[] cap;

    int[] dist;
    int[] prevNode;
    int[] prevEdge;
    boolean[] inQueue;
    Queue<Integer> queue;


    public void solution() throws IOException {
        init();
        printMCMF();
    }

    public void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim());

        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());
        E = N * M + M + N;

        head = new int[N + M + 2];
        Arrays.fill(head, -1);
        next = new int[2 * E];
        to = new int[2 * E];
        weight = new int[2 * E];
        cap = new int[2 * E];

        for(int from = 1; from <= N; from++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int size = Integer.parseInt(st.nextToken());

            for(int i = 0; i < size; i++) {
                int to = Integer.parseInt(st.nextToken()) + N;
                int cost = Integer.parseInt(st.nextToken());

                addEdge(from, to, cost, 1);
                addEdge(to, from, -cost, 0);
            }
        }

        for(int i = 1; i <= N; i++) {
            addEdge(0, i, 0, 1);
            addEdge(i,0, 0, 0);
        }
        for(int i = N + 1; i <= M + N; i++) {
            addEdge(i, N + M + 1, 0, 1);
            addEdge(N + M + 1, i, 0, 0);
        }

        dist = new int[N + M + 2];
        inQueue = new boolean[N + M + 2];
        prevNode = new int[N + M + 2];
        prevEdge = new int[N + M + 2];
        queue = new ArrayDeque<>();
    }

    private void addEdge(int from, int to, int cost, int cap) {
        this.to[edgeCount] = to;
        weight[edgeCount] = cost;
        this.cap[edgeCount] = cap;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private void printMCMF() {
        int minCost = 0;
        int flow = 0;

        while(spfa()) {
            for(int v = N + M + 1; v != 0; v = prevNode[v]) {
                int edge = prevEdge[v];

                cap[edge]--;
                cap[edge ^ 1]++;
            }
            flow++;
            minCost += dist[N + M + 1];
        }

        System.out.println(flow);
        System.out.println(minCost);
    }

    private boolean spfa() {
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prevNode, -1);
        Arrays.fill(inQueue, false);
        queue.clear();

        dist[0] = 0;
        inQueue[0] = true;
        queue.offer(0);

        while(!queue.isEmpty()) {
            int node = queue.poll();
            inQueue[node] = false;

            for(int edgeIdx = head[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                int cost = weight[edgeIdx];

                if(cap[edgeIdx] > 0 && dist[nextNode] > dist[node] + cost) {
                    dist[nextNode] = dist[node] + cost;
                    prevNode[nextNode] = node;
                    prevEdge[nextNode]= edgeIdx;

                    if(!inQueue[nextNode]) {
                        queue.add(nextNode);
                        inQueue[nextNode] = true;
                    }
                }
            }
        }

        return dist[N + M + 1] != Integer.MAX_VALUE;
    }
}