package com.baekjoon.baekjoon5820;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class Solution {

    static final int INF = 1_000_000_000;

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    int minUsed;
    int N;
    int K;
    int edgeCount;
    int[] head;
    int[] next;
    int[] to;
    int[] weight;
    int[] size;
    boolean[] removed;

    // 메모리/시간 초과 방지를 위해 재사용하는 전역 작업 배열
    boolean[] visited;
    int[] currentEdge;
    int[] minUseCount;

    public void solution() throws IOException {
        init();
        decompose(0);
        System.out.println(minUsed == INF ? -1 : minUsed);
    }

    private void init() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
        N = Integer.parseInt(st.nextToken());
        K = Integer.parseInt(st.nextToken());

        minUsed = INF;
        edgeCount = 0;
        head = new int[N];
        Arrays.fill(head, -1);
        next = new int[2 * N];
        to = new int[2 * N];
        weight = new int[2 * N];
        size = new int[N];
        removed = new boolean[N];

        visited = new boolean[N];
        currentEdge = new int[N];
        Arrays.fill(currentEdge, -2);
        minUseCount = new int[K + 1];
        Arrays.fill(minUseCount, INF);

        for (int i = 1; i < N; i++) {
            st = new StringTokenizer(br.readLine().trim(), " ");
            int node1 = Integer.parseInt(st.nextToken());
            int node2 = Integer.parseInt(st.nextToken());
            int w = Integer.parseInt(st.nextToken());

            addEdge(node1, node2, w);
            addEdge(node2, node1, w);
        }
    }

    private void addEdge(int from, int to, int weight) {
        this.to[edgeCount] = to;
        this.weight[edgeCount] = weight;
        next[edgeCount] = head[from];
        head[from] = edgeCount++;
    }

    private int checkSize(int node) {
        Deque<int[]> dfs = new ArrayDeque<>();
        List<Integer> visitedNodes = new ArrayList<>();

        visited[node] = true;
        visitedNodes.add(node);
        dfs.push(new int[]{node, -1});

        while (!dfs.isEmpty()) {
            int[] state = dfs.peek();
            int currentNode = state[0];
            int parentNode = state[1];

            if (currentEdge[currentNode] == -2) {
                size[currentNode] = 1;
                currentEdge[currentNode] = head[currentNode];
            }

            if (currentEdge[currentNode] == -1) {
                dfs.poll();
                if (parentNode != -1) {
                    size[parentNode] += size[currentNode];
                }
                continue;
            }

            for (int edgeIdx = currentEdge[currentNode]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                currentEdge[currentNode] = next[edgeIdx];
                if (visited[nextNode] || removed[nextNode]) {
                    continue;
                }

                visited[nextNode] = true;
                visitedNodes.add(nextNode);
                dfs.push(new int[]{nextNode, currentNode});
                break;
            }
        }

        // 사용한 노드들만 원래 상태로 복구 (O(서브트리 크기))
        for (int v : visitedNodes) {
            visited[v] = false;
            currentEdge[v] = -2;
        }

        return size[node];
    }

    private int findCentroid(int root) {
        int totalSize = checkSize(root);
        int curr = root;
        int parent = -1;

        tar:while (true) {
            for (int edgeIdx = head[curr]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];

                if (nextNode == parent || removed[nextNode]) {
                    continue;
                }

                if (size[nextNode] > totalSize / 2) {
                    parent = curr;
                    curr = nextNode;
                    continue tar;
                }
            }

            return curr;
        }
    }

    private void decompose(int node) {
        int centroid = findCentroid(node);

        Deque<int[]> dfs = new ArrayDeque<>();
        List<int[]> updateOrder = new ArrayList<>();
        List<Integer> visitedNodes = new ArrayList<>();
        List<Integer> usedDists = new ArrayList<>();

        minUseCount[0] = 0;
        usedDists.add(0);

        dfs.push(new int[]{centroid, -1, 0, 0});
        visitedNodes.add(centroid);

        while (!dfs.isEmpty()) {
            int[] state = dfs.peek();
            int currentNode = state[0];
            int parentNode = state[1];
            int distSum = state[2];
            int depth = state[3];

            if (currentEdge[currentNode] == -2) {
                currentEdge[currentNode] = head[currentNode];
            }

            if (currentEdge[currentNode] == -1) {
                dfs.poll();

                if (parentNode == centroid) {
                    for (int[] order : updateOrder) {
                        int targetDist = order[0];
                        int usedEdgeCount = order[1];

                        if (minUseCount[targetDist] == INF) {
                            usedDists.add(targetDist);
                        }
                        minUseCount[targetDist] = Math.min(minUseCount[targetDist], usedEdgeCount);
                    }
                    updateOrder.clear();
                }

                continue;
            }

            for (int edgeIdx = currentEdge[currentNode]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
                int nextNode = to[edgeIdx];
                int dist = this.weight[edgeIdx];
                int nextDistSum = distSum + dist;
                currentEdge[currentNode] = next[edgeIdx];

                if (nextNode == parentNode || removed[nextNode]) {
                    continue;
                }

                if (nextDistSum > K) {
                    continue;
                }

                if (minUseCount[K - nextDistSum] != INF) {
                    minUsed = Math.min(minUsed, minUseCount[K - nextDistSum] + depth + 1);
                }

                updateOrder.add(new int[]{nextDistSum, depth + 1});

                visitedNodes.add(nextNode);
                dfs.push(new int[]{nextNode, currentNode, nextDistSum, depth + 1});
                break;
            }
        }

        for (int v : visitedNodes) {
            currentEdge[v] = -2;
        }
        for (int d : usedDists) {
            minUseCount[d] = INF;
        }

        removed[centroid] = true;
        for (int edgeIdx = head[centroid]; edgeIdx != -1; edgeIdx = next[edgeIdx]) {
            int nextNode = to[edgeIdx];
            if (!removed[nextNode]) {
                decompose(nextNode);
            }
        }
    }
}