import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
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
    int[] cap;

    public void solution() throws IOException {
        init();
        int answer = getMaxFlow();
        System.out.println(answer);
    }

    public void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim());

        V = Integer.parseInt(st.nextToken());
        E = Integer.parseInt(st.nextToken());

        edgeCount = 0;
        head = new int[V + 1];
        Arrays.fill(head, -1);
        next = new int[2 * E];
        to = new int[2 * E];
        cap = new int[2 * E];

        for(int i = 0; i < E; i++) {
            st = new StringTokenizer(br.readLine().trim());
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());

            addEdge(node1, node2, 1);
            addEdge(node2, node1, 0);
        }


    }

    private void addEdge(int from, int to, int cap){
        this.to[edgeCount] = to;
        this.cap[edgeCount] = cap;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private int getMaxFlow() {
        int flow = 0;
        boolean[] visited = new boolean[V + 1];

        while(true){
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
        if(node == 2) {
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