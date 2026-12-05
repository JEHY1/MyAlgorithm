import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int UPDATE_COMMAND = 1;
    static final int QUERY_COMMAND = 2;

    int V;
    int E;
    int[] in;
    int[] inCost;
    int[] inEdge;
    int[] size;
    int[] parent;
    int[] strongSize;
    int[] strongEdge;
    int[] chainHead;

    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] weight;

    int[] tree;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        preProcessing();
        readQueryAndExecution(br);
    }

    private void init(BufferedReader br) throws IOException {
        V = Integer.parseInt(br.readLine().trim());
        E = V - 1;
        edgeCount = 1;
        in = new int[V + 1];
        inCost = new int[V];
        inEdge = new int[2 * E + 2];
        size = new int[V + 1];
        Arrays.fill(size, 1);
        parent = new int[V + 1];
        strongSize = new int[V + 1];
        strongEdge = new int[V + 1];
        Arrays.fill(strongEdge, -1);
        chainHead = new int[V];

        head = new int[V + 1];
        Arrays.fill(head, -1);
        next = new int[2 * E + 1];
        to = new int[2 * E + 1];
        weight = new int[2 * E + 1];

        for(int i = 0; i < E; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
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

    private void preProcessing() {
        dfs();
        dfs2();
        buildSegTree();
    }

    private void dfs() {
        Deque<int[]> dfsStack = new ArrayDeque<>();
        boolean[] visited= new boolean[V + 1];
        int[] currentEdge = new int[V + 1];
        Arrays.fill(currentEdge, -2);

        visited[1] = true;
        dfsStack.push(new int[] {1, 0, -1});

        while(!dfsStack.isEmpty()) {
            int[] state = dfsStack.peek();
            int node = state[0];
            int parent = state[1];
            int parentEdge = state[2];

            if(currentEdge[node] == -1) {
                size[parent] += size[node];

                if(strongSize[parent] < size[node]) {
                    strongSize[parent] = size[node];
                    strongEdge[parent] = parentEdge;
                }

                dfsStack.pop();
                continue;
            }
            else if(currentEdge[node] == -2) {
                currentEdge[node] = head[node];
            }

            for(int edgeIdx = currentEdge[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                currentEdge[node] = next[edgeIdx];

                if(visited[nextNode]) {
                    continue;
                }

                visited[nextNode] = true;
                dfsStack.push(new int[] {nextNode, node, edgeIdx});
                break;
            }
        }
    }

    private void dfs2() {
        int inCount = 0;
        Deque<int[]> dfsStack = new ArrayDeque<>();
        boolean[] visited = new boolean[V + 1];
        int[] currentEdge = new int[V + 1];
        Arrays.fill(currentEdge, -2);

        in[1] = inCount++;
        visited[1] = true;
        dfsStack.push(new int[] {1, 0, 0});

        while(!dfsStack.isEmpty()) {
            int[] state = dfsStack.peek();
            int node = state[0];
            int chainHead = state[1];
            int depth = state[2];
            int strongEdge = this.strongEdge[node];

            if(strongEdge != -1 && !visited[to[strongEdge]]) {
                int strongNode = to[strongEdge];
                in[strongNode] = inCount;
                this.chainHead[in[strongNode]] = chainHead;
                inEdge[strongEdge] = inCount;
                parent[inCount] = in[node];
                inEdge[((strongEdge - 1) ^ 1) + 1] = inCount;
                inCost[inCount++] = weight[strongEdge];

                visited[strongNode] = true;
                dfsStack.push(new int[] {strongNode, chainHead, depth + 1});
                continue;
            }

            if(currentEdge[node] == -1) {
                dfsStack.pop();
                continue;
            }
            else if(currentEdge[node] == -2) {
                currentEdge[node] = head[node];
            }

            for(int edgeIdx = currentEdge[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                int cost = weight[edgeIdx];

                currentEdge[node] = next[edgeIdx];

                if(visited[nextNode]) {
                    continue;
                }

                in[nextNode] = inCount;
                this.chainHead[in[nextNode]] = in[nextNode];
                inEdge[edgeIdx] = inCount;
                parent[inCount] = in[node];
                inEdge[((edgeIdx - 1) ^ 1) + 1] = inCount;
                inCost[inCount++] = cost;

                visited[nextNode] = true;
                dfsStack.push(new int[] {nextNode, in[nextNode], depth + 1});
                break;
            }
        }
    }

    private void buildSegTree() {
        tree = new int[4 * V];
        build(1, 0, V - 1);
    }

    private int build(int node, int start, int end) {
        if(start == end) {
            return tree[node] = inCost[start];
        }

        int mid = start + (end - start) / 2;

        int a = build(node * 2, start, mid);
        int b = build(node * 2 + 1, mid + 1, end);

        return tree[node] = Math.max(a, b);
    }

    private int query(int node, int start, int end, int left, int right) {
        if(start > right || end < left) {
            return Integer.MIN_VALUE;
        }

        if(start >= left && end <= right) {
            return tree[node];
        }

        int mid = start + (end - start) / 2;

        int a = query(node * 2, start, mid, left, right);
        int b = query(node * 2 + 1, mid + 1, end, left, right);

        return Math.max(a, b);
    }

    private int updateTree(int node, int start, int end, int in, int value) {
        if(start == end) {
            return tree[node] = value;
        }

        int mid = start + (end - start) / 2;

        int a;
        int b;
        if(in <= mid) {
            a = updateTree(node * 2, start, mid, in, value);
            b = tree[node * 2 + 1];
        }
        else {
            a = tree[node * 2];
            b = updateTree(node * 2 + 1, mid + 1, end, in, value);
        }
        return tree[node] = Math.max(a, b);
    }

    private int executionQuery(int node1, int node2) {
        if(node1 == node2) {
            return 0;
        }

        int maxValue = Integer.MIN_VALUE;

        int in1 = in[node1];
        int in2 = in[node2];

        while(true) {
            if(chainHead[in1] == chainHead[in2]) {
                if(in1 > in2) {
                    int temp = in1;
                    in1 = in2;
                    in2 = temp;
                }
                else if(in1 == in2) {
                    return maxValue;
                }

                int chainMaxValue = query(1, 0, V - 1, in1 + 1, in2);

                return Math.max(maxValue, chainMaxValue);
            }

            if(in2 > in1) {
                int temp = in1;
                in1 = in2;
                in2 = temp;
            }

            int chainMaxValue = query(1, 0, V - 1, chainHead[in1], in1);
            maxValue = Math.max(maxValue, chainMaxValue);

            in1 = parent[chainHead[in1]];
        }
    }

    private void update(int edgeIdx, int value) {
        int in = inEdge[edgeIdx * 2];
        updateTree(1, 0, V - 1, in, value);
    }

    private void readQueryAndExecution(BufferedReader br) throws IOException {
        StringBuilder sb = new StringBuilder();

        int M = Integer.parseInt(br.readLine().trim());
        for(int i = 0; i < M; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
            int command = Integer.parseInt(st.nextToken());

            if(command == UPDATE_COMMAND) {
                int edgeIdx = Integer.parseInt(st.nextToken());
                int value = Integer.parseInt(st.nextToken());
                update(edgeIdx, value);
            }
            else if(command == QUERY_COMMAND) {
                int from = Integer.parseInt(st.nextToken());
                int to = Integer.parseInt(st.nextToken());

                int maxCost = executionQuery(from, to);
                sb.append(maxCost).append('\n');
            }
        }

        System.out.print(sb.toString());
    }
}