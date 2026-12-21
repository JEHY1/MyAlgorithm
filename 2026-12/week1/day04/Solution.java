import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    static final int MAX_A = 1000000;
    
    int N;
    int[] arr;
    int[][] query;

    public void solution() throws IOException {
        init();
        int[] answer = getAnswer();
        printAnswer(answer);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine().trim());
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
        arr = new int[N + 1];
        for (int i = 1; i <= N; i++) {
            arr[i] = Integer.parseInt(st.nextToken());
        }

        int queryCount = Integer.parseInt(br.readLine().trim());
        query = new int[queryCount][];
        for (int i = 0; i < queryCount; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            query[i] = new int[]{i, Integer.parseInt(st.nextToken()), Integer.parseInt(st.nextToken())};
        }

        final int sqrtN = (int) Math.sqrt(N);

        Arrays.sort(query, (a, b) -> {
            if (a[1] / sqrtN == b[1] / sqrtN) {
                return Integer.compare(a[2], b[2]);
            }

            return Integer.compare(a[1] / sqrtN, b[1] / sqrtN);
        });
    }

    private int[] getAnswer() {
        int[] answer = new int[query.length];
        int subsetDistinctSize = 1;
        int[] atomCount = new int[MAX_A + 1];
        int left = 1;
        int right = 1;
        atomCount[arr[1]]++;

        for (int q = 0; q < query.length; q++) {
            int[] query = this.query[q];
            int queryNum = query[0];
            int i = query[1];
            int j = query[2];

            answer[queryNum] = subsetDistinctSize = getQueryAnswer(left, right, i, j, subsetDistinctSize, atomCount);
            left = i;
            right = j;
        }

        return answer;
    }

    private int getQueryAnswer(int left, int right, int i, int j, int size, int[] atomCount) {
        while (i < left) {
            int atom = arr[left - 1];

            if (atomCount[atom] == 0) {
                size++;
            }
            atomCount[atom]++;
            left--;
        }

        while (j > right) {
            int atom = arr[right + 1];

            if (atomCount[atom] == 0) {
                size++;
            }
            atomCount[atom]++;
            right++;
        }

        while (i > left) {
            int atom = arr[left];
            atomCount[atom]--;

            if (atomCount[atom] == 0) {
                size--;
            }

            left++;
        }

        while (j < right) {
            int atom = arr[right];
            atomCount[atom]--;

            if (atomCount[atom] == 0) {
                size--;
            }

            right--;
        }

        return size;
    }

    private void printAnswer(int[] answer) {
        StringBuilder sb = new StringBuilder();
        for(int a : answer) {
            sb.append(a).append('\n');
        }

        System.out.print(sb.toString());
    }
}