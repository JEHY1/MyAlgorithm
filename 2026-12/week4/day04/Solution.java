import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final char CHANGE = 'p';
    static final char PRINT = 'u';

    int V;
    int E;
    int M;

    int[] tree;
    int[] lazy;

    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] price;

    int[] priceSortedWithRank = new int[V + 1];
    int[] visitedSortedWithRank = new int[V + 1];

    int[] in;
    int[] out;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        getPriceSortedWithRank();
        buildSegmentTree();
        executionQuerys(br);
    }

    private void init(BufferedReader br) throws IOException {
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
        V = Integer.parseInt(st.nextToken());
        E = V - 1;
        M = Integer.parseInt(st.nextToken());

        tree = new int[4 * V];
        lazy = new int[4 * V];

        edgeCount = 0;
        head = new int[V + 1];
        Arrays.fill(head, -1);
        next = new int[E];
        to = new int[E];
        price = new int[V + 1];

        int leaderPrice = Integer.parseInt(br.readLine().trim());
        price[1] = leaderPrice;

        for(int i = 2; i <= V; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int price = Integer.parseInt(st.nextToken());
            int parent = Integer.parseInt(st.nextToken());

            this.price[i] = price;
            addEdge(parent, i);
        }

        priceSortedWithRank = new int[V + 1];
        visitedSortedWithRank = new int[V + 1];

        in = new int[V + 1];
        out = new int[V + 1];
    }

    private void addEdge(int from, int to) {
        this.to[edgeCount] = to;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private void getPriceSortedWithRank() {
        int visitedNodeIdx = 0;

        int[] currentEdge = new int[V + 1];
        Arrays.fill(currentEdge, -2);
        int lastLeaf = -1;

        int stackIdx = 0;
        int[] dfsCurrentNode = new int[V];

        dfsCurrentNode[stackIdx] = 1;

        while(stackIdx >= 0) {
            int node = dfsCurrentNode[stackIdx];

            if(currentEdge[node] == -2) {
                priceSortedWithRank[visitedNodeIdx] = price[node];
                visitedSortedWithRank[node] = visitedNodeIdx;

                currentEdge[node] = head[node];

                int edgeIdx = currentEdge[node];

                if(edgeIdx == -1) {
                    in[node] = -1;
                    lastLeaf = visitedNodeIdx;
                }
                else{
                    in[node] = visitedNodeIdx + 1;
                }

                visitedNodeIdx++;
            }

            if(currentEdge[node] == -1) {
                out[node] = lastLeaf;

                stackIdx--;
                continue;
            }

            int edgeIdx = currentEdge[node];
            currentEdge[node] = next[edgeIdx];

            int nextNode = to[edgeIdx];
            dfsCurrentNode[++stackIdx] = nextNode;
        }
    }

    private void buildSegmentTree() {
        build(1, 0, V - 1);
    }

    private void build(int node, int start, int end) {
        if(start == end) {
            tree[node] = priceSortedWithRank[start];
            return;
        }

        int mid = start + (end - start) / 2;

        build(node * 2, start, mid);
        build(node * 2 + 1, mid + 1, end);
    }

    private void push(int node, int start, int end) {
        if(lazy[node] == 0) {
            return;
        }

        tree[node] += lazy[node];

        if(start != end) {
            lazy[node * 2] += lazy[node];
            lazy[node * 2 + 1] += lazy[node];
        }

        lazy[node] = 0;
    }

    private void add(int tar, int val) {
        int left = in[tar];
        int right = out[tar];

        if(left == -1) {
            return;
        }

        add(1, 0, V - 1, left, right, val);
    }

    private void add(int node, int start, int end, int left, int right, int val) {
        push(node, start, end);

        if(start > right || end < left) {
            return;
        }

        if(start >= left && end <= right) {
            tree[node] += val;

            if(start != end) {
                lazy[node * 2] += val;
                lazy[node * 2 + 1] += val;
            }

            return;
        }

        int mid = start + (end - start) / 2;

        add(node * 2, start, mid, left, right, val);
        add(node * 2 + 1, mid + 1, end, left, right, val);
    }

    private int query(int tar) {
        return query(1, 0, V - 1, tar);
    }

    private int query(int node, int start, int end, int tar) {
        while(true) {
            push(node, start, end);

            if(start == end) {
                return tree[node];
            }

            int mid = start + (end - start) / 2;

            if(tar <= mid) {
                node *= 2;
                end = mid;
            }
            else {
                node = node * 2 + 1;
                start = mid + 1;
            }
        }
    }

    private void executionQuerys(BufferedReader br) throws IOException{
        StringBuilder sb = new StringBuilder();

        for(int i = 0; i < M; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

            char command = st.nextToken().charAt(0);
            int tar = Integer.parseInt(st.nextToken());
            int segTreeIdx = visitedSortedWithRank[tar];

            if(command == CHANGE) {
                int val = Integer.parseInt(st.nextToken());
                add(tar, val);
            }
            else if(command == PRINT) {
                int answer = query(segTreeIdx);
                sb.append(answer).append('\n');
            }
        }

        System.out.print(sb.toString());
    }
}