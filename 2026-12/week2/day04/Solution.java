import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    int N;
    int M;
    int nodeCount;
    int[] arr;
    int[] sortedArr;
    int[] root;
    int[] tree;
    int[] leftChild;
    int[] rightChild;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        buildPST();
        solve(br);
    }

    private void init(BufferedReader br) throws IOException {
        StringTokenizer st = new StringTokenizer(br.readLine().trim());
        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());

        nodeCount = 0;
        arr = new int[N];
        root = new int[N + 1];
        tree = new int[4 * N + 20 * N];
        leftChild = new int[4 * N + 20 * N];
        rightChild = new int[4 * N + 20 * N];

        st = new StringTokenizer(br.readLine().trim());

        for(int i = 0; i < N; i++) {
            arr[i] = Integer.parseInt(st.nextToken());
        }

        sortedArr = arr.clone();
        Arrays.sort(sortedArr);
    }

    private void buildPST() {
        root[0] = buildBasedTree(0, N - 1);
        for(int i = 0; i < N; i++) {
            root[i + 1] = update(root[i], 0, N - 1, arr[i]);
        }
    }

    private int buildBasedTree(int start, int end) {
        int currentNode = ++nodeCount;
        if(start == end) {
            return currentNode;
        }

        int mid = start + (end - start) / 2;

        leftChild[currentNode] = buildBasedTree(start, mid);
        rightChild[currentNode] = buildBasedTree(mid + 1, end);

        return currentNode;
    }

    private int update(int prev, int start, int end, int val) {
        int currentNode = ++nodeCount;
        tree[currentNode] = tree[prev] + 1;

        int mid = start + (end - start) / 2;

        if(start == end) {
            return currentNode;
        }

        if(val <= sortedArr[mid]) {
            leftChild[currentNode] = update(leftChild[prev], start, mid, val);
            rightChild[currentNode] = rightChild[prev];
        }
        else {
            leftChild[currentNode] = leftChild[prev];
            rightChild[currentNode] = update(rightChild[prev], mid + 1, end, val);
        }

        return currentNode;
    }

    private void solve(BufferedReader br) throws IOException{
        StringBuilder sb = new StringBuilder();
        for(int q = 0; q < M; q++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
            int i = Integer.parseInt(st.nextToken());
            int j = Integer.parseInt(st.nextToken());
            int k = Integer.parseInt(st.nextToken());
            int answer = query(i, j, k);
            sb.append(answer).append('\n');
        }

        System.out.print(sb.toString());
    }

    private int query(int i, int j, int k) {
        return query(root[i - 1], root[j], k, 0, N - 1);
    }

    private int query(int node1, int node2, int k, int start, int end) {
        if(start == end) {
            return sortedArr[start];
        }

        int mid = start + (end - start) / 2;
        int diff = tree[leftChild[node2]] - tree[leftChild[node1]];

        if(k <= diff) {
            return query(leftChild[node1], leftChild[node2], k, start, mid);
        }
        else {
            return query(rightChild[node1], rightChild[node2], k - diff, mid + 1, end);
        }
    }
}