import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    String s;
    int N;

    public void solution() throws IOException {
        StringBuilder sb = new StringBuilder();
        init();
        int[] suffixArr = getSuffixArray();
        for(int i : suffixArr) {
            sb.append(i + 1).append(' ');
        }
        sb.append('\n');
        int[] LCP = getLCP(suffixArr);
        sb.append('x').append(' ');

        for(int i = 1; i < N; i++) {
            sb.append(LCP[i]).append(' ');
        }
        System.out.print(sb.toString());
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        s = br.readLine().trim();
        N = s.length();
        int[] sa = new int[N];
    }

    private int[] getSuffixArray() {
        int[] sa = new int[N];
        int[] rank = new int[N];
        int[] newRank = new int[N];
        int[] tempSA = new int[N];

        int maxRange = Math.max(N, 256);
        int[] cnt = new int[maxRange + 1];

        for (int i = 0; i < N; i++) {
            sa[i] = i;
            rank[i] = s.charAt(i);
        }

        for (int t = 1; t < N; t *= 2) {
            Arrays.fill(cnt, 0);
            for (int i = 0; i < N; i++) {
                int secondKey = (i + t < N) ? rank[i + t] : 0;
                cnt[secondKey]++;
            }
            for (int i = 1; i <= maxRange; i++) {
                cnt[i] += cnt[i - 1];
            }

            for (int i = N - 1; i >= 0; i--) {
                int secondKey = (sa[i] + t < N) ? rank[sa[i] + t] : 0;
                tempSA[--cnt[secondKey]] = sa[i];
            }

            Arrays.fill(cnt, 0);
            for (int i = 0; i < N; i++) {
                cnt[rank[tempSA[i]]]++;
            }
            for (int i = 1; i <= maxRange; i++) {
                cnt[i] += cnt[i - 1];
            }
            for (int i = N - 1; i >= 0; i--) {
                int firstKey = rank[tempSA[i]];
                sa[--cnt[firstKey]] = tempSA[i];
            }

            newRank[sa[0]] = 1;
            for (int i = 1; i < N; i++) {
                int prev = sa[i - 1];
                int curr = sa[i];

                int prevSecond = (prev + t < N) ? rank[prev + t] : 0;
                int currSecond = (curr + t < N) ? rank[curr + t] : 0;

                if (rank[prev] != rank[curr] || prevSecond != currSecond) {
                    newRank[curr] = newRank[prev] + 1;
                } else {
                    newRank[curr] = newRank[prev];
                }
            }

            System.arraycopy(newRank, 0, rank, 0, N);

            if (rank[sa[N - 1]] == N) {
                break;
            }
        }

        return sa;
    }

    private int[] getLCP(int[] sa) {
        int[] lcp = new int[N];
        int[] rank = new int[N];

        for(int i = 0; i < N; i++) {
            rank[sa[i]] = i;
        }

        int len = 0;
        for(int i = 0; i < N; i++) {
            int suffixRank = rank[i];
            if(suffixRank == 0) {
                continue;
            }

            int prevSuffix = sa[suffixRank - 1];

            while(i + len < N && prevSuffix + len < N && s.charAt(i + len) == s.charAt(prevSuffix + len)) {
                len++;
            }

            lcp[suffixRank] = len;
            len = len > 0 ? len - 1 : len;
        }

        return lcp;
    }
}