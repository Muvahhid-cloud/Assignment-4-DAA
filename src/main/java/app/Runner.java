package app;

import com.fasterxml.jackson.databind.*;
import graph.common.Graph;
import graph.metrics.SimpleMetrics;
import graph.metrics.Metrics;
import graph.scc.SCCFinder;
import graph.scc.SCCFinder.Result;
import graph.topo.TopoSorter;
import graph.dagsp.DAGShortestPaths;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Runner that processes all JSON datasets under /data, computes:
 * - SCCs (Tarjan) + condensation graph
 * - Topological order of condensation DAG
 * - Shortest paths and longest path on condensation DAG (or original DAG if acyclic)
 * - Records metrics and writes CSV summary to /output/results.csv
 */
public class Runner {
    public static void main(String[] args) throws Exception {
        ObjectMapper om = new ObjectMapper();
        Path dataDir = Paths.get("data");
        if (!Files.exists(dataDir)) {
            System.err.println("data/ directory not found.");
            return;
        }
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dataDir, "*.json")) {
            for (Path p : ds) files.add(p);
        }
        Files.createDirectories(Paths.get("output"));
        Path csv = Paths.get("output/results.csv");
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(csv))) {
            pw.println("dataset,n,edges,isDAG,scc_count,largest_scc_size,tarjan_visits,tarjan_edges,kahn_pops,kahn_pushes,dagsp_relaxations,elapsed_ms,source,critical_path_length,critical_path_nodes");
            for (Path p : files) {
                JsonNode root = om.readTree(p.toFile());
                boolean directed = root.path("directed").asBoolean(true);
                int n = root.path("n").asInt();
                Graph g = new Graph(n, directed);
                int edgeCount = 0;
                for (JsonNode e : root.path("edges")) {
                    int u = e.path("u").asInt();
                    int v = e.path("v").asInt();
                    long w = e.path("w").asLong(1);
                    g.addEdge(u, v, w);
                    edgeCount++;
                }
                int source = root.path("source").asInt(0);
                Metrics metrics = new SimpleMetrics();
                metrics.startTimer();
                SCCFinder scc = new SCCFinder(g, metrics);
                Result r = scc.runTarjan();
                metrics.stopTimer();
                int sccCount = r.components.size();
                int largest = 0;
                for (List<Integer> c : r.components) largest = Math.max(largest, c.size());
                boolean isDAG = true;
                // if any component size >1 then original graph had cycles
                if (largest > 1) isDAG = false;
                // topological order on condensation graph
                List<Integer> topo = Collections.emptyList();
                long tarjanVisits = ((SimpleMetrics)metrics).get("tarjan_visits");
                long tarjanEdges = ((SimpleMetrics)metrics).get("tarjan_edges");
                long kahnPops = 0, kahnPushes = 0, dagspRelax = 0;
                long elapsedMs = metrics.elapsedNanos() / 1_000_000;
                int criticalLen = 0;
                String criticalPathStr = "";
                try {
                    TopoSorter ts = new TopoSorter(r.condensation, metrics);
                    topo = ts.kahn();
                    kahnPops = ((SimpleMetrics)metrics).get("kahn_pops");
                    kahnPushes = ((SimpleMetrics)metrics).get("kahn_pushes");
                    // run DAGSP on condensation graph using source component
                    int compSource = r.compId[source];
                    DAGShortestPaths dsp = new DAGShortestPaths(r.condensation, metrics);
                    List<Integer> topoList = topo;
                    DAGShortestPaths.Result longRes = dsp.longestFrom(compSource, topoList);
                    dagspRelax = ((SimpleMetrics)metrics).get("dagsp_long_relax");
                    // find farthest reachable component
                    long best = Long.MIN_VALUE / 4;
                    int bestIdx = -1;
                    for (int i = 0; i < r.condensation.n; i++) {
                        if (longRes.dist[i] > best) { best = longRes.dist[i]; bestIdx = i; }
                    }
                    if (bestIdx != -1 && best > Long.MIN_VALUE / 8) {
                        List<Integer> compPath = DAGShortestPaths.reconstruct(longRes.parent, bestIdx);
                        // expand component path to original node path (pick representative nodes)
                        List<Integer> nodePath = new ArrayList<>();
                        for (int c : compPath) {
                            List<Integer> compNodes = r.components.get(c);
                            nodePath.addAll(compNodes);
                        }
                        criticalLen = (int) best;
                        criticalPathStr = nodePath.toString();
                    }
                } catch (Exception ex) {
                    // condensation may still be a DAG but topological sort could fail if something wrong
                }
                // snapshot of counters
                dagspRelax = ((SimpleMetrics)metrics).get("dagsp_relaxations") + ((SimpleMetrics)metrics).get("dagsp_long_relax");
                pw.printf(Locale.ROOT, "%s,%d,%d,%b,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s\n",
                        p.getFileName().toString(),
                        n, edgeCount, isDAG, sccCount, largest,
                        tarjanVisits, tarjanEdges, kahnPops, kahnPushes,
                        dagspRelax, elapsedMs, source, criticalLen, criticalPathStr);
                System.out.println("Processed " + p.getFileName());
            }
            System.out.println("Results written to output/results.csv");
        }
    }
}
