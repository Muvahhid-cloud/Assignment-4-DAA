package graph.common;

import java.util.*;

/**
 * Directed weighted graph representation.
 */
public class Graph {
    public final int n;
    public final boolean directed;
    public final List<Edge>[] adj;

    @SuppressWarnings("unchecked")
    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adj = new List[n];
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
    }

    public static class Edge {
        public final int u, v;
        public final long w;
        public Edge(int u, int v, long w) { this.u = u; this.v = v; this.w = w; }
        public String toString() { return u + "->" + v + "(" + w + ")"; }
    }

    public void addEdge(int u, int v, long w) {
        adj[u].add(new Edge(u, v, w));
        if (!directed) adj[v].add(new Edge(v, u, w));
    }
}
