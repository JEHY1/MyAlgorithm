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
    int[][] validTask;
    int[] currentAssigned;

    public void solution() throws IOException {
        init();
        int answer = getMaxTaskCount();
        System.out.println(answer);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim());
        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());

        validTask = new int[N + 1][];
        currentAssigned = new int[M + 1];

        for(int i = 1; i <= N; i++) {
            st = new StringTokenizer(br.readLine().trim());
            int size = Integer.parseInt(st.nextToken());
            validTask[i] = new int[size];

            for(int j = 0; j < size; j++) {
                validTask[i][j] = Integer.parseInt(st.nextToken());
            }
        }
    }

    private int getMaxTaskCount() {
        int count = 0;
        boolean[] visited = new boolean[M + 1];

        for(int i = 1; i <= N; i++) {
            if(dfs(i, visited)) {
                count++;
            }
            Arrays.fill(visited, false);
        }

        return count;
    }

    private boolean dfs(int staffNum, boolean[] visited) {
        for(int task : validTask[staffNum]) {

            if(visited[task]) {
                continue;
            }

            visited[task] = true;

            if(currentAssigned[task] == 0) {
                currentAssigned[task] = staffNum;
                return true;
            }
            else {
                int manager = currentAssigned[task];
                if(dfs(manager, visited)){
                    currentAssigned[task] = staffNum;
                    return true;
                }
            }
        }

        return false;
    }
}