package graph.scc;

import graph.common.Graph;
import graph.metrics.SimpleMetrics;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SCCFinderTest {
    @Test
    public void testSimpleCycle() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1); g.addEdge(1,2,1); g.addEdge(2,0,1);
        SimpleMetrics metrics = new SimpleMetrics();
        SCCFinder scc = new SCCFinder(g, metrics);
        SCCFinder.Result r = scc.runTarjan();
        // whole graph is one SCC
        assertEquals(1, r.components.size());
        assertEquals(3, r.components.get(0).size());
    }

    @Test
    public void testTwoSCCs() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1); g.addEdge(1,0,1); // scc1
        g.addEdge(2,3,1); // scc2 (size1 each)
        SimpleMetrics metrics = new SimpleMetrics();
        SCCFinder scc = new SCCFinder(g, metrics);
        SCCFinder.Result r = scc.runTarjan();
        assertEquals(3, r.components.size());
    }
}
