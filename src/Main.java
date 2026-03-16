import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        int S = Integer.parseInt(st.nextToken());
        int T = Integer.parseInt(st.nextToken());

        int[] unloaded = new int[S + 1];
        int[] loaded   = new int[S + 1];
        int maxCargo = 0;

        for (int i = 0; i < S; i++) {
            st = new StringTokenizer(br.readLine());
            int s       = Integer.parseInt(st.nextToken());
            int cUnload = Integer.parseInt(st.nextToken());
            int cLoad   = Integer.parseInt(st.nextToken());
            unloaded[s] = cUnload;
            loaded[s]   = cLoad;
            if (cUnload > maxCargo) maxCargo = cUnload;
            if (cLoad   > maxCargo) maxCargo = cLoad;
        }

        List<Integer>[] adj = new ArrayList[S + 1];
        for (int i = 0; i <= S; i++) adj[i] = new ArrayList<>();

        for (int i = 0; i < T; i++) {
            st = new StringTokenizer(br.readLine());
            int from = Integer.parseInt(st.nextToken());
            int to   = Integer.parseInt(st.nextToken());
            adj[from].add(to);
        }

        int s0 = Integer.parseInt(br.readLine().trim());

        int bitSize = maxCargo + 1;

        BitSet[] inSets  = new BitSet[S + 1];
        BitSet[] outSets = new BitSet[S + 1];
        for (int i = 0; i <= S; i++) {
            inSets[i]  = new BitSet(bitSize);
            outSets[i] = new BitSet(bitSize);
        }

        BitSet[] unloadMask = new BitSet[S + 1];
        for (int i = 0; i <= S; i++) {
            unloadMask[i] = new BitSet(bitSize);
            if (unloaded[i] > 0) unloadMask[i].set(unloaded[i]);
        }

        if (loaded[s0] > 0) outSets[s0].set(loaded[s0]);

        ArrayDeque<Integer> worklist = new ArrayDeque<>();
        boolean[] inQueue = new boolean[S + 1];

        for (int v : adj[s0]) {
            if (!inQueue[v]) {
                worklist.add(v);
                inQueue[v] = true;
            }
        }

        for (int v : adj[s0]) {
            inSets[v].or(outSets[s0]);
        }

        while (!worklist.isEmpty()) {
            int u = worklist.poll();
            inQueue[u] = false;

            BitSet newOut = (BitSet) inSets[u].clone();
            newOut.andNot(unloadMask[u]);
            if (loaded[u] > 0) newOut.set(loaded[u]);

            if (newOut.equals(outSets[u])) continue;
            outSets[u] = newOut;

            for (int v : adj[u]) {
                BitSet oldIn = (BitSet) inSets[v].clone();
                inSets[v].or(outSets[u]);

                if (!inSets[v].equals(oldIn) && !inQueue[v]) {
                    worklist.add(v);
                    inQueue[v] = true;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int s = 1; s <= S; s++) {
            sb.append("Station ").append(s).append(" arrives with: ");

            BitSet in = inSets[s];
            if (in.isEmpty()) {
                sb.append("No cargo");
            } else {
                for (int i = in.nextSetBit(0); i >= 0; i = in.nextSetBit(i + 1)) {
                    sb.append(i).append(" ");
                }
            }
            sb.append("\n");
        }

        System.out.print(sb);
    }
}