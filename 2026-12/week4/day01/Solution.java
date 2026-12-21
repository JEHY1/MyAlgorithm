import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Solution {
	
	public static void main(String[] args) throws IOException {
		new Solution().solution();
	}
	
	static final int DELETE_EDGE = 0;
	static final int QUERY = 1;
	
	int N;
	int Q;
	int totalQueryCount;
	int[] parents;
	int[] root;
	int[] size;
	int[][] querys;
	
	public void solution() throws IOException {
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		init(br);
		querys(br);
	}
	
	private void init(BufferedReader br) throws IOException {
		StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
		N = Integer.parseInt(st.nextToken());
		Q = Integer.parseInt(st.nextToken());
		totalQueryCount = Q + N - 1;
		
		parents = new int[N + 1];
		root = new int[N + 1];
		size = new int[N + 1];
		
		parents[1] = 1;
		root[1] = 1;
		size[1] = 1;		
		for(int i = 2 ; i <= N; i++) {
			int parent = Integer.parseInt(br.readLine().trim());
			parents[i] = parent;
			root[i] = i;
			size[i] = 1;
		}
	}
	
	private void querys(BufferedReader br) throws IOException{
		StringBuilder sb = new StringBuilder();		
		querys = new int[totalQueryCount][];
		int answerCount = 0;
		String[] answers = new String[Q];
		
		for(int i = 0; i < totalQueryCount; i++) {
			StringTokenizer st = new StringTokenizer(br.readLine().trim(), " ");
			querys[i] = getQuery(st);			
		}
		
		for(int i = totalQueryCount - 1; i >= 0; i--) {
			int[] query = querys[i];
			
			if(query[0] == DELETE_EDGE) {
				int node = query[1];
				int parent = parents[node];
				union(node, parent);
			}
			else if(query[0] == QUERY) {
				String result = find(query[1]) == find(query[2]) ? "YES" : "NO";
				answers[answerCount++] = result;
			}
		}		
		
		for(int i = Q - 1; i >= 0; i--) {			
			sb.append(answers[i]).append('\n');
		}
		
		System.out.print(sb.toString());
	}
	
	private int[] getQuery(StringTokenizer st) {
		int[] query = new int[3];
		int idx = 0;
		while(st.hasMoreTokens()) {
			int k = Integer.parseInt(st.nextToken());
			query[idx++] = k;
		}

		return query;
	}
	
	private int find(int x) {
		if(x == root[x]) {
			return x;
		}
		
		return root[x] = find(root[x]);
	}
	
	private void union(int a, int b) {
		a = find(a);
		b = find(b);
		
		if(a == b) {
			return;
		}
		
		if(size[a] < size[b]) {
			int temp = a;
			a = b;
			b = temp;
		}
		
		root[b] = a;
		size[a] += size[b];
	}	
}