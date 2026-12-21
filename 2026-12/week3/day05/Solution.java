import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int MOD = 1_000_000_007;

    int N;
    int L;
    int R;
    long[][][] dp;
    boolean[][][] visited;

    private void solution() throws IOException {
        init();
        long answer = getCombinationCount(N, L, R);
        System.out.print(answer);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

        N = Integer.parseInt(st.nextToken());
        L = Integer.parseInt(st.nextToken());
        R = Integer.parseInt(st.nextToken());
        dp = new long[N + 1][N + 1][N + 1];
        visited = new boolean[N + 1][N + 1][N + 1];
    }

    private long getCombinationCount(int n, int l, int r) {
        if(n < 1 || l < 1 || r < 1) {
            return 0;
        }

        if(visited[n][l][r]) {
            return dp[n][l][r];
        }

        visited[n][l][r] = true;

        if(n == 1) {
            if(l == 1 && r == 1) {
                return dp[n][l][r] = 1;
            }
            return 0;
        }

        long left = getCombinationCount(n - 1, l - 1, r);
        long mid = getCombinationCount(n - 1, l, r) * (n - 2);
        long right = getCombinationCount(n - 1, l, r - 1);

        return dp[n][l][r] = (left + mid + right) % MOD;
    }
}