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
    int[][] edges;

    int KRTCount;
    int[] root;
    int[] size;
    int[] leftChild;
    int[] rightChild;
    int[] mapper;
    boolean[] isRoot;

    int maxBinaryLCADepth;
    int[] depth;
    int[][] LCA;


    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        buildKRT();
        buildLCA();
        solveQuerys(br);
    }

    private void init(BufferedReader br) throws IOException {
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
        V = Integer.parseInt(st.nextToken());
        E = Integer.parseInt(st.nextToken());

        KRTCount = 1;
        root = new int[2 * V];
        size = new int[2 * V];
        for(; KRTCount <= V; KRTCount++) {
            root[KRTCount] = KRTCount;
            size[KRTCount] = 1;
        }
        leftChild = new int[2 * V];
        rightChild = new int[2 * V];
        isRoot = new boolean[2 * V];

        maxBinaryLCADepth = Integer.numberOfTrailingZeros(Integer.highestOneBit(V));
        depth = new int[2 * V];
        LCA = new int[2 * V][maxBinaryLCADepth + 1];
        mapper = new int[2 * V];

        edges = new int[E][];
        for(int i = 0; i < E; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());
            int weight = Integer.parseInt(st.nextToken());

            edges[i] = new int[] {node1, node2, weight};
        }

        Arrays.sort(edges, (a, b) -> Integer.compare(a[2], b[2]));
    }

    private int find(int x) {
        if(x == root[x]) {
            return x;
        }

        return root[x] = find(root[x]);
    }

    private void union(int a, int b, int weight) {
        a = find(a);
        b = find(b);

        if(a == b) {
            return;
        }

        int newKRTNum = KRTCount++;
        isRoot[newKRTNum] = true;
        root[newKRTNum] = newKRTNum;
        mapper[newKRTNum] = weight;
        leftChild[newKRTNum] = a;
        rightChild[newKRTNum] = b;
        isRoot[a] = false;
        isRoot[b] = false;

        root[a] = newKRTNum;
        root[b] = newKRTNum;

        size[newKRTNum] = size[a] + size[b];
    }

    private void buildKRT() {
        for(int[] edge : edges) {
            union(edge[0], edge[1], edge[2]);
        }
    }

    private void buildLCA() {
        int p = -1;
        int[] nodes = new int[V];
        int[] depths = new int[V];
        int[] parents = new int[V];

        boolean[] visited = new boolean[2 * V];
        boolean[] visitedLeft = new boolean[2 * V];
        boolean[] visitedRight = new boolean[2 * V];

        for(int i = V + 1; i < KRTCount; i++) {
            if(isRoot[i]) {
                nodes[++p] = i;
                depths[p] = 0;
                parents[p] = 0;
            }
        }

        while(p >= 0) {
            int node = nodes[p];
            int depth = depths[p];
            int parent = parents[p];

            if(!visited[node]) {
                visited[node] = true;

                this.depth[node] = depth;
                LCA[node][0] = parent;

                for(int n = 1; n <= maxBinaryLCADepth; n++) {
                    LCA[node][n] = LCA[LCA[node][n - 1]][n - 1];
                }
            }

            if(node <= V) {
                p--;
                continue;
            }

            if(!visitedLeft[node]) {
                p++;
                nodes[p] = leftChild[node];
                depths[p] = depth + 1;
                visitedLeft[node] = true;
                parents[p] = node;
                continue;
            }
            else if(!visitedRight[node]){
                p++;
                nodes[p] = rightChild[node];
                depths[p] = depth + 1;
                visitedRight[node] = true;
                parents[p] = node;
                continue;
            }

            p--;
        }
    }

    private void solveQuerys(BufferedReader br) throws IOException{
        StringBuilder sb = new StringBuilder();
        int m = Integer.parseInt(br.readLine().trim());

        for(int i = 0; i < m; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());

            int lca = getLCA(x, y);

            if(lca == -1) {
                sb.append(-1).append('\n');
            }
            else {
                sb.append(mapper[lca]).append(' ').append(size[lca]).append('\n');
            }
        }

        System.out.print(sb.toString());
    }

    private int getLCA(int x, int y) {
        if(x == y || find(x) != find(y)) {
            return -1;
        }

        if(depth[x] < depth[y]) {
            int temp = x;
            x = y;
            y = temp;
        }

        int diffDepth = depth[x] - depth[y];

        x = getHighDepthNode(x, diffDepth);

        for(int n = maxBinaryLCADepth; n >= 0; n--) {
            int tempX = LCA[x][n];
            int tempY = LCA[y][n];

            if(tempX != tempY) {
                x = tempX;
                y = tempY;
            }
        }

        return LCA[x][0];
    }

    private int getHighDepthNode(int node, int move) {
        while(move != 0) {
            int sel = move & -move;
            int n = Integer.numberOfTrailingZeros(sel);
            move ^= sel;

            node = LCA[node][n];
        }

        return node;
    }
}