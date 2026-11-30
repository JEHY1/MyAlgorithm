import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException{
        new Solution().solution();
    }

    int V;
    int E;

    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] weight;

    int[] depth;
    int[][] minCost;
    int[][] maxCost;
    int[][] parentNode;

    int maxN;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        preprocessing();
        inputQueryAndGetAnswer(br);
    }

    private void init(BufferedReader br) throws IOException {
        edgeCount = 0;
        V = Integer.parseInt(br.readLine().trim());
        E = V - 1;

        head = new int[V + 1];
        Arrays.fill(head, -1);
        next = new int[2 * E];
        to = new int[2 * E];
        weight = new int[2 * E];

        maxN = Integer.numberOfTrailingZeros(Integer.highestOneBit(V));
        depth = new int[V + 1];
        minCost = new int[V + 1][maxN + 1];
        maxCost = new int[V + 1][maxN + 1];
        parentNode = new int[V + 1][maxN + 1];
        for(int i = 0; i <= V; i++) {
            Arrays.fill(maxCost[i], Integer.MIN_VALUE);
            Arrays.fill(minCost[i], Integer.MAX_VALUE);
        }

        for(int i = 0; i < E; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());
            int cost = Integer.parseInt(st.nextToken());

            addEdge(node1, node2, cost);
            addEdge(node2, node1, cost);
        }
    }

    private void addEdge(int from, int to, int cost) {
        this.to[edgeCount] = to;
        weight[edgeCount] = cost;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private void preprocessing() {
        Deque<Integer> dfsStack = new ArrayDeque<>();
        boolean[] visited = new boolean[V + 1];

        visited[1] = true;
        dfsStack.push(1);

        while(!dfsStack.isEmpty()) {
            int currentNode = dfsStack.pop();

            for(int edgeIdx = head[currentNode]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                int cost = weight[edgeIdx];

                if(visited[nextNode]) {
                    continue;
                }

                saveParentAndValue(nextNode, currentNode, cost);
                visited[nextNode] = true;
                dfsStack.push(nextNode);
            }
        }
    }

    private void saveParentAndValue(int node, int parentNode, int cost) {
        depth[node] = depth[parentNode] + 1;
        this.parentNode[node][0] = parentNode;
        minCost[node][0] = cost;
        maxCost[node][0] = cost;

        for(int n = 1; n <= maxN; n++) {
            parentNode = this.parentNode[node][n - 1];
            this.parentNode[node][n] = this.parentNode[parentNode][n - 1];
            minCost[node][n] = Math.min(minCost[node][n - 1], minCost[parentNode][n - 1]);
            maxCost[node][n] = Math.max(maxCost[node][n - 1], maxCost[parentNode][n - 1]);
        }
    }

    private int[] getMinMaxCost(int node1, int node2) {
        if(depth[node2] > depth[node1]) {
            int temp = node1;
            node1 = node2;
            node2 = temp;
        }
//        else if(node1 == node2) {
//            return new int[] {0, 0};
//        }

        int[] minMaxCost = skipDepthAndGetMinMax(node1, depth[node1] - depth[node2]);
        node1 = minMaxCost[0];
        int minCost = minMaxCost[1];
        int maxCost = minMaxCost[2];

        if(node1 == node2) {
            return new int[] {minCost, maxCost};
        }

        for(int n = maxN; n >= 0; n--) {
            if(parentNode[node1][n] != parentNode[node2][n]) {
                minCost = Math.min(minCost, Math.min(this.minCost[node1][n], this.minCost[node2][n]));
                maxCost = Math.max(maxCost, Math.max(this.maxCost[node1][n], this.maxCost[node2][n]));

                node1 = parentNode[node1][n];
                node2 = parentNode[node2][n];
            }
        }

        minCost = Math.min(minCost, Math.min(this.minCost[node1][0], this.minCost[node2][0]));
        maxCost = Math.max(maxCost, Math.max(this.maxCost[node1][0], this.maxCost[node2][0]));

        return new int[] {minCost, maxCost};
    }

    private void inputQueryAndGetAnswer(BufferedReader br) throws IOException {
        StringBuilder sb = new StringBuilder();
        int K = Integer.parseInt(br.readLine().trim());
        for(int i = 0; i < K; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());
            int[] minMaxCost = getMinMaxCost(node1, node2);

            sb.append(minMaxCost[0]).append(' ').append(minMaxCost[1]).append('\n');
        }

        System.out.println(sb.toString());
    }

    private int[] skipDepthAndGetMinMax(int node, int i) {
        int minCost = Integer.MAX_VALUE;
        int maxCost = Integer.MIN_VALUE;
        while(i != 0) {
            int sel = i & -i;
            int n = Integer.numberOfTrailingZeros(sel);
            i ^= sel;

            minCost = Math.min(minCost, this.minCost[node][n]);
            maxCost = Math.max(maxCost, this.maxCost[node][n]);
            node = parentNode[node][n];
        }

        return new int[] {node, minCost, maxCost};
    }
}