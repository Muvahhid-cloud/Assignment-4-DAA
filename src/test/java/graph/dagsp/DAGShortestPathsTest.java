package graph.dagsp;

import graph.common.Graph;
import graph.metrics.SimpleMetrics;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class DAGShortestPathsTest {
    @Test
    public void testShortestOnSimpleDAG() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,2); g.addEdge(0,2,5); g.addEdge(1,2,1); g.addEdge(2,3,3);
        SimpleMetrics metrics = new SimpleMetrics();
        DAGShortestPaths dsp = new DAGShortestPaths(g, metrics);
        // topo order for this simple DAG: 0,1,2,3
        List<Integer> topo = List.of(0,1,2,3);
        DAGShortestPaths.Result res = dsp.shortestFrom(0, topo);
        assertEquals(0, res.dist[0]);
        assertEquals(2, res.dist[1]);
        assertEquals(3, res.dist[2]);
        assertEquals(6, res.dist[3]);
    }

    @Test
    public void testLongestOnSimpleDAG() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,2); g.addEdge(1,2,3); g.addEdge(0,2,1); g.addEdge(2,3,4);
        SimpleMetrics metrics = new SimpleMetrics();
        DAGShortestPaths dsp = new DAGShortestPaths(g, metrics);
        List<Integer> topo = List.of(0,1,2,3);
        DAGShortestPaths.Result res = dsp.longestFrom(0, topo);
        assertEquals(9, res.dist[3]); // 0->1->2->3 = 2+3+4 =9
    }
}
