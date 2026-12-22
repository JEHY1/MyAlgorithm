import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final String END_SIGN = "0 0";
    static final String UNION_SIGN = "!";
    static final String QUESTION_SIGN = "?";
    static final int MAX_M = 100_000;

    int[] root;
    long[] weightDiff;
    int[] size;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);

        while(true) {
            String input = br.readLine().trim();
            if(input.equals(END_SIGN)) {
                break;
            }

            StringTokenizer st = new StringTokenizer(input, " ");
            int N = Integer.parseInt(st.nextToken());
            int M = Integer.parseInt(st.nextToken());

            launchTestcase(br, N, M);
        }
    }

    private void init(BufferedReader br) throws IOException{
        root = new int[MAX_M + 1];
        size = new int[MAX_M + 1];
        weightDiff = new long[MAX_M + 1];
    }
    private void launchTestcase(BufferedReader br, int N, int M) throws IOException {
        StringBuilder sb = new StringBuilder();
        reset(N);

        for(int i = 0; i < M; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim());
            String sign = st.nextToken();
            int a = Integer.parseInt(st.nextToken());
            int b = Integer.parseInt(st.nextToken());

            if(sign.equals(UNION_SIGN)) {
                int w = Integer.parseInt(st.nextToken());
                union(a, b, w);
            }
            else if(sign.equals(QUESTION_SIGN)) {
                String answer = getAnswer(a, b);
                sb.append(answer).append('\n');
            }
        }

        System.out.print(sb.toString());
    }

    private void reset(int N) {
        for(int i = 1; i <= N; i++) {
            root[i] = i;
            size[i] = 1;
            weightDiff[i] = 0;
        }
    }

    private int find(int x) {
        if(x == root[x]) {
            return x;
        }

        int p = find(root[x]);
        weightDiff[x] = weightDiff[root[x]] + weightDiff[x];
        root[x] = p;

        return p;
    }

    private void union(int a, int b, int w) {
        int rootA = find(a);
        int rootB = find(b);

        if(rootA == rootB) {
            return;
        }

        if (size[rootA] < size[rootB]) {
            int temp = rootA;
            rootA = rootB;
            rootB = temp;
            w = -w;

            temp = a;
            a = b;
            b = temp;
        }

        root[rootB] = rootA;
        weightDiff[rootB] = w - weightDiff[b] + weightDiff[a];
        size[rootA] += size[rootB];
    }

    private String getAnswer(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);

        if(rootA != rootB) {
            return "UNKNOWN";
        }

        return (weightDiff[b] - weightDiff[a]) + "";
    }
}