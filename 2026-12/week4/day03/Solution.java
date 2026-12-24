import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    int edgeCount;
    int V;
    int E;
    int[] head;
    int[] next;
    int[] to;

    int[] dfsn;
    int[] low;

    public void solution() throws IOException {
        init();
        buildLowLink();
        printBridge();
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

        for(int i = 0; i < E; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());

            addEdge(node1, node2);
            addEdge(node2, node1);
        }

        dfsn = new int[V + 1];
        low = new int[V + 1];
    }

    private void addEdge(int from, int to) {
        this.to[edgeCount] = to;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private void buildLowLink() {
        int order = 0;

        int dfsIdx = -1;
        int[] dfsCurrentNode = new int[V];
        int[] dfsParentNode = new int[V];
        boolean[] visited = new boolean[V + 1];
        int[] currentEdge = new int[V + 1];
        Arrays.fill(currentEdge, -2);

        visited[1] = true;
        dfsCurrentNode[++dfsIdx] = 1;
        dfsParentNode[dfsIdx] = -1;

        while(dfsIdx >= 0) {
            int node = dfsCurrentNode[dfsIdx];
            int parent = dfsParentNode[dfsIdx];

            if(currentEdge[node] == -2) {
                dfsn[node] = low[node] = order++;
                currentEdge[node] = head[node];
            }

            if(currentEdge[node] == -1) {
                if(parent != -1) {
                    low[parent] = Math.min(low[parent], low[node]);
                }
                dfsIdx--;
                continue;
            }

            for(int edgeIdx = currentEdge[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                currentEdge[node] = next[edgeIdx];
                int nextNode = to[edgeIdx];

                if(nextNode == parent) {
                    continue;
                }

                if(visited[nextNode]) {
                    low[node] = Math.min(low[node], dfsn[nextNode]);
                    continue;
                }

                visited[nextNode] = true;
                dfsParentNode[++dfsIdx] = node;
                dfsCurrentNode[dfsIdx] = nextNode;

                break;
            }
        }
    }

    private void printBridge() {
        StringBuilder sb = new StringBuilder();
        List<int[]> bridges = new ArrayList<>();

        int dfsIdx = -1;
        boolean[] visited = new boolean[V + 1];
        int[] dfsCurrentNode = new int[V];
        int[] currentEdge = new int[V + 1];
        Arrays.fill(currentEdge, -2);

        visited[1] = true;
        dfsCurrentNode[++dfsIdx] = 1;

        while(dfsIdx >= 0) {
            int node = dfsCurrentNode[dfsIdx];

            if(currentEdge[node] == -2) {
                currentEdge[node] = head[node];
            }

            if(currentEdge[node] == -1) {
                dfsIdx--;
                continue;
            }

            for(int edgeIdx = currentEdge[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                currentEdge[node] = next[edgeIdx];
                int nextNode = to[edgeIdx];

                if(visited[nextNode]) {
                    continue;
                }

                visited[nextNode] = true;

                if(low[nextNode] > dfsn[node]) {
                    int A = Math.min(node, nextNode);
                    int B = Math.max(node, nextNode);

                    bridges.add(new int[] {A, B});
                }

                dfsCurrentNode[++dfsIdx] = nextNode;
                break;
            }
        }

        bridges.sort((a, b) -> {
            if(a[0] == b[0]) {
                return Integer.compare(a[1], b[1]);
            }

            return Integer.compare(a[0], b[0]);
        });

        sb.append(bridges.size()).append('\n');
        for(int[] bridge : bridges) {
            sb.append(bridge[0]).append(' ').append(bridge[1]).append('\n');
        }

        System.out.print(sb.toString());
    }
}