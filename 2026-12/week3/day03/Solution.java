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
    int[][] points;
    int[] convexHull;

    public void solution() throws IOException {
        init();
        if (N == 2) {
            System.out.print(dist(0, 1));
            return;
        }
        convexHull = getConvexHull();
        double answer = getMaxLength();
        System.out.print(answer);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        N = Integer.parseInt(br.readLine().trim());
        points = new int[N][2];

        for (int i = 0; i < N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");

            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());

            points[i][0] = x;
            points[i][1] = y;
        }

        Arrays.sort(points, (a, b) -> {
            if (a[0] == b[0]) {
                return Integer.compare(a[1], b[1]);
            }

            return Integer.compare(a[0], b[0]);
        });
    }

    private long CCW(int a, int b, int c) {
        int[] p1 = points[a];
        int[] p2 = points[b];
        int[] p3 = points[c];

        long dx1 = (long) p2[0] - p1[0];
        long dy1 = (long) p2[1] - p1[1];
        long dx2 = (long) p3[0] - p1[0];
        long dy2 = (long) p3[1] - p1[1];

        return dx1 * dy2 - dy1 * dx2;
    }

    private int[] getConvexHull() {
        int lowerConvexHullCount = 0;
        int upperConvexHullCount = 0;
        int[] lower = new int[N];
        int[] upper = new int[N];

        for (int i = 0; i < N; i++) {
            while (lowerConvexHullCount >= 2 && CCW(lower[lowerConvexHullCount - 2], lower[lowerConvexHullCount - 1], i) <= 0) {
                lowerConvexHullCount--;
            }
            lower[lowerConvexHullCount++] = i;
        }

        for (int i = N - 1; i >= 0; i--) {
            while (upperConvexHullCount >= 2 && CCW(upper[upperConvexHullCount - 2], upper[upperConvexHullCount - 1], i) <= 0) {
                upperConvexHullCount--;
            }
            upper[upperConvexHullCount++] = i;
        }

        int hullSize = lowerConvexHullCount + upperConvexHullCount - 2;
        int[] convexHull = new int[hullSize];

        System.arraycopy(lower, 0, convexHull, 0, lowerConvexHullCount);
        System.arraycopy(upper, 1, convexHull, lowerConvexHullCount, upperConvexHullCount - 2);

        return convexHull;
    }

    private double getMaxLength() {
        int m = convexHull.length;
        if (m == 2) {
            return dist(convexHull[0], convexHull[1]);
        }

        double maxLength = 0.0;
        int p3 = 1;

        for (int a = 0; a < m; a++) {
            int b = (a + 1) % m;
            int p1 = convexHull[a];
            int p2 = convexHull[b];

            while (true) {
                int next = (p3 + 1) % m;
                long curArea = Math.abs(CCW(p1, p2, convexHull[p3]));
                long nextArea = Math.abs(CCW(p1, p2, convexHull[next]));

                if (nextArea > curArea) {
                    p3 = next;
                } else {
                    break;
                }
            }

            maxLength = Math.max(maxLength, dist(p1, convexHull[p3]));
            maxLength = Math.max(maxLength, dist(p2, convexHull[p3]));
        }

        return maxLength;
    }

    private double dist(int a, int b) {
        int[] p1 = points[a];
        int[] p2 = points[b];

        long dx = (long) p2[0] - p1[0];
        long dy = (long) p2[1] - p1[1];

        return Math.sqrt((double) dx * dx + (double) dy * dy);
    }
}