package graph.dagsp;

import graph.common.Graph;
import graph.metrics.Metrics;

import java.util.*;

/**
 * DAG shortest paths (single-source) and longest path (critical) implementation.
 * Weight model: edge weights (documented in README).
 */
public class DAGShortestPaths {
    private final Graph g;
    private final Metrics metrics;

    public DAGShortestPaths(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public Result(long[] dist, int[] parent) { this.dist = dist; this.parent = parent; }
    }

    public Result shortestFrom(int src, List<Integer> topoOrder) {
        int n = g.n;
        long INF = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[src] = 0;
        // process only nodes in topoOrder sequence
        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (Graph.Edge e : g.adj[u]) {
                metrics.inc("dagsp_relaxations");
                if (dist[e.v] > dist[u] + e.w) {
                    dist[e.v] = dist[u] + e.w;
                    parent[e.v] = u;
                }
            }
        }
        return new Result(dist, parent);
    }

    public Result longestFrom(int src, List<Integer> topoOrder) {
        int n = g.n;
        long NEG = Long.MIN_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, NEG);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[src] = 0;
        for (int u : topoOrder) {
            if (dist[u] == NEG) continue;
            for (Graph.Edge e : g.adj[u]) {
                metrics.inc("dagsp_long_relax");
                if (dist[e.v] < dist[u] + e.w) {
                    dist[e.v] = dist[u] + e.w;
                    parent[e.v] = u;
                }
            }
        }
        return new Result(dist, parent);
    }

    // reconstruct path from parent[]
    public static List<Integer> reconstruct(int[] parent, int target) {
        if (target < 0) return Collections.emptyList();
        Deque<Integer> dq = new ArrayDeque<>();
        int cur = target;
        while (cur != -1) {
            dq.push(cur);
            cur = parent[cur];
        }
        return new ArrayList<>(dq);
    }
}
