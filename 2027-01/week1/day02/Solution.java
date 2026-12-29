import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    private static final int MAX_SUM = 2000;


    boolean[] isPrime;

    int[] arr;
    List<Integer> odds;

    int N;
    int E;
    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] cap;

    public void solution() throws IOException {
        init();
        printOnesPairs();
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine().trim());
        E = N * (N - 1);

        edgeCount = 0;
        head = new int[N];
        Arrays.fill(head, -1);
        next = new int[E];
        to = new int[E];
        cap = new int[E];

        arr = new int[N];
        odds = new ArrayList<>();

        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

        for(int i = 0; i < N; i++) {
            int num = Integer.parseInt(st.nextToken());
            arr[i] = num;

            if(num % 2 == 1) {
                odds.add(i);
            }
        }

        buildPrimeNum();

        for(int i = 0; i < N; i++) {
            int num1 = arr[i];
            if(num1 % 2 == 0) {
                continue;
            }

            for(int j = 0; j < N; j++) {
                int num2 = arr[j];
                if(num2 % 2 == 1) {
                    continue;
                }

                if(!isPrime[num1 + num2]) {
                    continue;
                }

                addEdge(i, j, 1);
                addEdge(j, i, 0);
            }
        }
    }

    private void buildPrimeNum() {
        isPrime = new boolean[MAX_SUM];
        Arrays.fill(isPrime, true);

        isPrime[0] = false;
        isPrime[1] = false;

        for(int i = 2; i * i < MAX_SUM; i++) {
            if(!isPrime[i]) {
                continue;
            }

            for(int j = i * i; j < MAX_SUM; j += i) {
                isPrime[j] = false;
            }
        }
    }

    private void addEdge(int from, int to, int cap) {
        this.to[edgeCount] = to;
        this.cap[edgeCount] = cap;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private void printOnesPairs() {
        if(arr.length - odds.size() * 2 != 0) {
            System.out.print(-1);
            return;
        }

        List<Integer> pairs = new ArrayList<>();
        boolean[] visited = new boolean[N];

        tar:for(int i = 1; i < N; i++) {
            int candidate = arr[i];

            for(int j = 0; j < edgeCount; j += 2) {
                cap[j] = 1;
                cap[j ^ 1] = 0;
            }

            if(!isPrime[candidate + arr[0]]) {
                continue;
            }

            for(int oddIdx : odds) {
                if(oddIdx == 0 || oddIdx == i) {
                    continue;
                }

                Arrays.fill(visited, false);
                visited[0] = true;
                visited[i] = true;
                visited[oddIdx] = true;

                if(!dfs(oddIdx, visited)) {
                    continue tar;
                }
            }

            pairs.add(candidate);
        }

        if(pairs.isEmpty()) {
            System.out.print(-1);
            return;
        }

        pairs.sort(Integer::compare);

        StringBuilder sb = new StringBuilder();
        for(int pair : pairs) {
            sb.append(pair).append(' ');
        }

        System.out.println(sb.toString());
    }

    private boolean dfs(int node, boolean[] visited) {
        for(int edgeIdx = head[node]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
            int nextNode = to[edgeIdx];

            if(cap[edgeIdx] <= 0) {
                continue;
            }

            if(visited[nextNode]) {
                if(arr[node] % 2 == 0) {
                    return false;
                }

                continue;
            }

            visited[nextNode] = true;

            if(dfs(nextNode, visited)) {
                cap[edgeIdx]--;
                cap[edgeIdx ^ 1]++;
                return true;
            }
            else {
                if(arr[node] % 2 == 0) {
                    return false;
                }
            }
        }

        return arr[node] % 2 == 0;
    }
}