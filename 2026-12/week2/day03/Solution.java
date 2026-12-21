import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Queue;

public class Solution {

    public static void main(String[] args) throws IOException{
        new Solution().solution();
    }

    static final int OFFSET = 'a';

    int N;
    Node root;

    public void solution() throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        init(br);
        buildFailLink();

        int Q = Integer.parseInt(br.readLine().trim());
        for(int i = 0; i < Q; i++) {
            String s = br.readLine().trim();
            sb.append(isFiltered(s) ? "YES" : "NO").append('\n');
        }

        System.out.print(sb.toString());
    }

    private void init(BufferedReader br) throws IOException {
        N = Integer.parseInt(br.readLine().trim());
        root = new Node();

        for(int i = 0; i < N; i++) {
            String input = br.readLine().trim();
            addString(input);
        }
    }

    private void addString(String s) {
        int currentIdx = 0;
        Node currentNode = root;

        while(s.length() != currentIdx) {
            int currentChar = s.charAt(currentIdx) - OFFSET;

            if(currentNode.child[currentChar] == null) {
                currentNode.child[currentChar] = new Node();
            }
            currentNode = currentNode.child[currentChar];
            currentIdx++;
        }

        currentNode.isEnd = true;
    }

    private void buildFailLink() {
        root.failLink = root;

        Queue<Node> queue = new ArrayDeque<>();
        for(Node rc : root.child) {
            if(rc == null) {
                continue;
            }
            rc.failLink = root;
            queue.offer(rc);
        }

        while(!queue.isEmpty()) {
            Node node = queue.poll();

            for(int i = 0; i < 26; i++) {
                Node dest = node.failLink;
                Node nextNode = node.child[i];

                if(nextNode == null) {
                    continue;
                }

                while(dest.child[i] == null && dest != root) {
                    dest = dest.failLink;
                }

                if(dest.child[i] != null) {
                    nextNode.failLink = dest.child[i];
                    if(nextNode.failLink.isEnd) {
                        nextNode.isEnd = true;
                    }
                }
                else {
                    nextNode.failLink = root;
                }

                queue.offer(nextNode);
            }
        }
    }

    private boolean isFiltered(String s) {
        int currentIdx = 0;
        Node currentNode = root;

        while(currentIdx != s.length()) {
            int currentChar = s.charAt(currentIdx) - OFFSET;

            while(currentNode.child[currentChar] == null && currentNode != root) {
                currentNode = currentNode.failLink;
            }

            if(currentNode.child[currentChar] != null) {
                currentNode = currentNode.child[currentChar];
            }

            if(currentNode.isEnd) {
                return true;
            }

            currentIdx++;
        }

        return false;
    }

    public static class Node {
        Node[] child = new Node[26];
        Node failLink;
        boolean isEnd = false;
    }
}