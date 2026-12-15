import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int MOD = 1_000_000_007;

    int T;
    int N;
    int D;
    int[][][] graphs;

    public void solution() throws IOException {
        init();
        int[][] matrix = getMatrix();
        printMatrix(matrix);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

        T = Integer.parseInt(st.nextToken());
        N = Integer.parseInt(st.nextToken());
        D = Integer.parseInt(st.nextToken());

        graphs = new int[T][N + 1][N + 1];

        for(int i = 0; i < T; i++) {
            int M = Integer.parseInt(br.readLine().trim());
            for(int j = 0; j < M; j++) {
                st = new StringTokenizer(br.readLine().trim(), " ");
                int from = Integer.parseInt(st.nextToken());
                int to = Integer.parseInt(st.nextToken());
                int cnt = Integer.parseInt(st.nextToken());

                graphs[i][from][to] = cnt;
            }
        }
    }

    private int[][] getMatrix() {
        int[][] matrix = graphs[0];
        for(int t = 1; t < T; t++) {
            matrix = getMatrixMultiply(matrix, graphs[t]);
        }

        int pow = D / T;
        int mod = D % T;
        matrix = getMatrixPow(matrix, pow);

        for(int i = 0; i < mod; i++) {
            matrix = getMatrixMultiply(matrix, graphs[i]);
        }

        return matrix;
    }

    private int[][] getMatrixMultiply(int[][] matrix1, int[][] matrix2) {
        int[][] matrix = new int[N + 1][N + 1];

        for (int i = 1; i <= N; i++) {
            for (int k = 1; k <= N; k++) {
                if (matrix1[i][k] == 0) continue;
                for (int j = 1; j <= N; j++) {
                    long val = (long) matrix1[i][k] * matrix2[k][j] % MOD;
                    matrix[i][j] = (int) ((matrix[i][j] + val) % MOD);
                }
            }
        }

        return matrix;
    }

    private int[][] getMatrixPow(int[][] matrix, int pow) {
        if(pow == 1) {
            return matrix;
        }
        else if(pow == 0) {
            int[][] identityMatrix = new int[N + 1][N + 1];

            for(int i = 1; i <= N; i++) {
                identityMatrix[i][i] = 1;
            }

            return identityMatrix;
        }

        boolean isOdd = (pow & 1) == 1;
        int[][] result = getMatrixPow(matrix, pow / 2);

        return isOdd ? getMatrixMultiply(getMatrixMultiply(result, matrix), result) : getMatrixMultiply(result, result);
    }

    private void printMatrix(int[][] matrix) {
        StringBuilder sb = new StringBuilder();
        for(int i = 1; i <= N; i++) {
            for(int j = 1; j <= N; j++) {
                sb.append(matrix[i][j]).append(' ');
            }
            sb.append('\n');
        }

        System.out.println(sb.toString());
    }
}