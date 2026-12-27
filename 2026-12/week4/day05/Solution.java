import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int UPDATE = 1;
    static final int QUERY = 2;

    int N;
    int M;
    long[] tree;
    int[] arr;

    List<int[]> updates;
    List<int[]> querys;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        buildTree(1, 1, N);
        executionQuery();
    }

    private void init(BufferedReader br) throws IOException {
        N = Integer.parseInt(br.readLine().trim());
        arr = new int[N + 1];
        tree = new long[4 * N];

        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
        for(int i = 1; i <= N; i++) {
            arr[i] = Integer.parseInt(st.nextToken());
        }

        M = Integer.parseInt(br.readLine().trim());


        int queryCount = 0;
        int updateCount = 1;
        updates = new ArrayList<>();
        querys = new ArrayList<>();

        for(int i = 0; i < M; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int command = Integer.parseInt(st.nextToken());
            if(command == UPDATE) {
                int tar = Integer.parseInt(st.nextToken());
                int val = Integer.parseInt(st.nextToken());
                updates.add(new int[] {updateCount++, tar, val});
            }
            else if(command == QUERY) {
                int k = Integer.parseInt(st.nextToken());
                int left = Integer.parseInt(st.nextToken());
                int right = Integer.parseInt(st.nextToken());
                querys.add(new int[] {queryCount++, k, left, right});
            }
        }

        querys.sort((a, b) -> Integer.compare(a[1], b[1]));
    }

    private void executionQuery() {
        StringBuilder sb = new StringBuilder();

        int updateIndex = 0;
        long[] answers = new long[querys.size()];

        for (int[] query : querys) {
            int index = query[0];
            int k = query[1];
            int left = query[2];
            int right = query[3];

            for(; updateIndex < updates.size(); updateIndex++) {
                int[] update = updates.get(updateIndex);
                int order = update[0];
                int tar = update[1];
                int val = update[2];

                if(order > k) {
                    break;
                }
                update(1, 1, N, tar, val);
            }

            long answer = query(1, 1, N, left, right);
            answers[index] = answer;
        }

        for (long answer : answers) {
            sb.append(answer).append('\n');
        }

        System.out.print(sb.toString());
    }

    private long buildTree(int node, int start, int end) {
        if(start == end) {
            return tree[node] = arr[start];
        }

        int mid = start + (end - start) / 2;

        long a = buildTree(node * 2, start, mid);
        long b = buildTree(node * 2 + 1, mid + 1, end);

        return tree[node] = a + b;
    }

    private long update(int node, int start, int end, int tar, int val) {
        if(start == end) {
            return tree[node] = val;
        }

        int mid = start + (end - start) / 2;

        if(tar <= mid) {
            return tree[node] = update(node * 2, start, mid, tar, val) + tree[node * 2 + 1];
        }
        else {
            return tree[node] = tree[node * 2] + update(node * 2 + 1, mid + 1, end, tar, val);
        }
    }

    private long query(int node, int start, int end, int left, int right) {
        if(start > right || end < left) {
            return 0;
        }

        if(start >= left && end <= right) {
            return tree[node];
        }

        int mid = start + (end - start) / 2;

        long a = query(node * 2, start, mid, left, right);
        long b = query(node * 2 + 1, mid + 1, end, left, right);

        return a + b;
    }
}