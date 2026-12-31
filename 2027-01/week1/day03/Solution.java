import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        new Solution().solution();
    }

    final int OFFER = 1;
    final int DELETE = 2;
    final int QUERY = 3;

    Node root;
    int M;

    public void solution() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        executionQuery(br);
    }

    private void init(BufferedReader br) throws IOException{
        M = Integer.parseInt(br.readLine().trim());
        root = new Node();
        offer(0);
    }

    private void executionQuery(BufferedReader br) throws IOException {
        StringBuilder sb = new StringBuilder();

        for(int i = 0; i < M; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
            int command = Integer.parseInt(st.nextToken());
            int x = Integer.parseInt(st.nextToken());

            if(command == OFFER) {
                offer(x);
            }
            else if(command == DELETE) {
                delete(x);
            }
            else if(command == QUERY) {
                int answer = query(x);
                sb.append(answer).append('\n');
            }
        }

        System.out.print(sb.toString());
    }

    private void offer(int x) {
        Node currentNode = root;
        for (int i = 30; i >= 0; i--) {
            int bit = (x >>> i) & 1;
            if (currentNode.child[bit] == null) {
                currentNode.child[bit] = new Node();
            } else {
                currentNode.child[bit].count++;
            }
            currentNode = currentNode.child[bit];
        }
    }

    private void delete(int x) {
        Node currentNode = root;
        for (int i = 30; i >= 0; i--) {
            int bit = (x >>> i) & 1;
            currentNode.child[bit].count--;
            currentNode = currentNode.child[bit];
        }
    }

    private int query(int x) {
        int answer = 0;
        Node currentNode = root;

        for(int i = 30; i >= 0; i--) {
            int bit = (x >>> i) & 1;

            if(currentNode.child[bit ^ 1] != null && currentNode.child[bit ^ 1].count > 0) {
                answer |= (1 << i);
                currentNode = currentNode.child[bit ^ 1];
            }
            else {
                currentNode = currentNode.child[bit];
            }
        }

        return answer;
    }

    private static class Node {
        Node[] child;
        int count;

        public Node() {
            child = new Node[2];
            count = 1;
        }
    }
}