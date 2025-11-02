package graph.topo;

import graph.common.Graph;
import graph.metrics.Metrics;

import java.util.*;

/**
 * Kahn's algorithm for topological sorting on a DAG.
 */
public class TopoSorter {
    private final int n;
    private final List<Integer>[] adj;
    private final Metrics metrics;

    @SuppressWarnings("unchecked")
    public TopoSorter(Graph g, Metrics metrics) {
        this.n = g.n;
        this.adj = (List<Integer>[])(new List<?>[n]);
        for (int i = 0; i < n; i++) {
            List<Integer> list = new ArrayList<>();
            for (Graph.Edge e : g.adj[i]) list.add(e.v);
            this.adj[i] = list;
        }
        this.metrics = metrics;
    }

    public List<Integer> kahn() {
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) for (int v : adj[u]) indeg[v]++;
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) dq.add(i);
        List<Integer> order = new ArrayList<>();
        while (!dq.isEmpty()) {
            int u = dq.remove();
            order.add(u);
            metrics.inc("kahn_pops");
            for (int v : adj[u]) {
                indeg[v]--;
                metrics.inc("kahn_relax");
                if (indeg[v] == 0) {
                    dq.add(v);
                    metrics.inc("kahn_pushes");
                }
            }
        }
        if (order.size() != n) throw new IllegalStateException("Graph has cycles");
        return order;
    }
}
