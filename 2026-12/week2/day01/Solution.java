import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final long LOW_MASK = 0xFFFFFFFFL;

    int N;
    int M;
    int[] tree;
    int[] sortedY;
    long[] points;

    public void solution() throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int T = Integer.parseInt(br.readLine().trim());

        for(int test_case = 1; test_case <= T; test_case++) {
            init(br);
            long answer = getPairCount();
            sb.append(answer).append('\n');
        }

        System.out.print(sb.toString());
    }

    private void init(BufferedReader br) throws IOException {
        N = Integer.parseInt(br.readLine().trim());

        int[] xs = new int[N];
        int[] ys = new int[N];
        for (int i = 0; i < N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
            xs[i] = Integer.parseInt(st.nextToken());
            ys[i] = Integer.parseInt(st.nextToken());
        }
        
        sortedY = ys.clone();
        Arrays.sort(sortedY);
        M = 0;
        for (int i = 0; i < N; i++) {
            if (i == 0 || sortedY[i] != sortedY[i - 1]) {
                sortedY[M++] = sortedY[i];
            }
        }
        
        points = new long[N];
        for (int i = 0; i < N; i++) {
            int compY = Arrays.binarySearch(sortedY, 0, M, ys[i]) + 1;
            points[i] = ((long) xs[i] << 32) | (long) (Integer.MAX_VALUE - compY);
        }
        Arrays.sort(points);

        tree = new int[M + 1];
    }

    private long getPairCount() {
        long answer = 0;

        for(int i = 1; i <= N; i++) {
            int compY = Integer.MAX_VALUE - (int) (points[i - 1] & LOW_MASK);
            answer += getValidPair(compY, i);
            update(compY);
        }

        return answer;
    }

    private void update(int compY) {
        while(compY < tree.length) {
            tree[compY]++;
            compY += compY & -compY;
        }
    }

    private int getValidPair(int compY, int i) {
        return i - sum(compY - 1) - 1;
    }

    private int sum(int compY) {
        int sum = 0;
        while(compY != 0) {
            sum += tree[compY];
            compY ^= (compY & -compY);
        }

        return sum;
    }
}