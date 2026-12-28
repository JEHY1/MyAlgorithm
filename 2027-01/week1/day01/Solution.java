import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int INF = 1_000_000_000;

    int N;
    int P;

    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] cap;

    public void solution() throws IOException {
        init();
        int answer = getMaxFlow();
        System.out.print(answer);
    }

    private void init() throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

        N = Integer.parseInt(st.nextToken());
        P = Integer.parseInt(st.nextToken());
        int maxEdgeCount = 2 * N + 4 * P;

        edgeCount = 0;
        head = new int[2 * N + 1];
        Arrays.fill(head, -1);
        next = new int[maxEdgeCount];
        to = new int[maxEdgeCount];
        cap = new int[maxEdgeCount];

        for(int i = 1; i <= N; i++) {
            addEdge(i + N, i, 1);
            addEdge(i, i + N, 0);
        }

        for(int i = 0; i < P; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());

            addEdge(node1, node2 + N, INF);
            addEdge(node2 + N, node1, 0);

            addEdge(node2, node1 + N, INF);
            addEdge(node1 + N, node2, 0);
        }
    }

    private void addEdge(int from, int to, int cap) {
        this.to[edgeCount] = to;
        this.cap[edgeCount] = cap;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private int getMaxFlow() {
        int flow = 0;
        boolean[] visited = new boolean[2 * N + 1];
        while(true) {
            Arrays.fill(visited, false);
            visited[1] = true;

            if(!dfs(1, visited)) {
                break;
            }

            flow++;
        }

        return flow;
    }

    private boolean dfs(int node, boolean[] visited) {
        if(node == 2 + N) {
            return true;
        }

        for(int edgeIdx = head[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
            int nextNode = to[edgeIdx];

            if(visited[nextNode]) {
                continue;
            }

            if(cap[edgeIdx] <= 0) {
                continue;
            }

            visited[nextNode] = true;

            if(dfs(nextNode, visited)) {
                cap[edgeIdx]--;
                cap[edgeIdx ^ 1]++;

                return true;
            }
        }

        return false;
    }
}