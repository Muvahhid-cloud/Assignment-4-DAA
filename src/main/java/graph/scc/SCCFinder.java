package graph.scc;

import graph.common.Graph;
import graph.metrics.Metrics;

import java.util.*;

/**
 * Tarjan's algorithm for SCC detection and condensation graph construction.
 */
public class SCCFinder {
    private final Graph g;
    private final Metrics metrics;

    public SCCFinder(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public Result runTarjan() {
        int n = g.n;
        int[] disc = new int[n];
        int[] low = new int[n];
        boolean[] inStack = new boolean[n];
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
        Deque<Integer> stack = new ArrayDeque<>();
        List<List<Integer>> comps = new ArrayList<>();
        int time = 0;
        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) {
                time = dfs(i, time, disc, low, inStack, stack, comps);
            }
        }
        int[] compId = new int[n];
        Arrays.fill(compId, -1);
        for (int i = 0; i < comps.size(); i++) {
            for (int v : comps.get(i)) compId[v] = i;
        }
        // build condensation graph
        int m = comps.size();
        Graph cond = new Graph(m, true);
        Set<String> seen = new HashSet<>();
        for (int u = 0; u < n; u++) {
            for (Graph.Edge e : g.adj[u]) {
                int cu = compId[u];
                int cv = compId[e.v];
                if (cu != cv) {
                    String key = cu + "->" + cv;
                    if (!seen.contains(key)) {
                        cond.addEdge(cu, cv, e.w); // weight kept as one of edges (note: could be aggregated)
                        seen.add(key);
                    }
                }
            }
        }
        return new Result(comps, compId, cond);
    }

    private int dfs(int u, int time, int[] disc, int[] low, boolean[] inStack, Deque<Integer> stack, List<List<Integer>> comps) {
        disc[u] = low[u] = time++;
        stack.push(u);
        inStack[u] = true;
        metrics.inc("tarjan_visits");
        for (Graph.Edge e : g.adj[u]) {
            metrics.inc("tarjan_edges");
            int v = e.v;
            if (disc[v] == -1) {
                time = dfs(v, time, disc, low, inStack, stack, comps);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int w = stack.pop();
                inStack[w] = false;
                comp.add(w);
                if (w == u) break;
            }
            comps.add(comp);
            metrics.inc("tarjan_components");
        }
        return time;
    }

    public static class Result {
        public final List<List<Integer>> components;
        public final int[] compId;
        public final Graph condensation;
        public Result(List<List<Integer>> components, int[] compId, Graph condensation) {
            this.components = components;
            this.compId = compId;
            this.condensation = condensation;
        }
    }
}
