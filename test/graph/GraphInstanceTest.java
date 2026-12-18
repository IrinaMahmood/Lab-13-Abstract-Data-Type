/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */

package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * Testing strategy:
 *
 * add():
 *   Test adding a new vertex and adding duplicate vertices.
 *
 * set():
 *   Test adding edges, updating existing edge weights,
 *   removing edges using weight zero, and automatically
 *   adding vertices when creating an edge.
 *
 * remove():
 *   Test removing existing and non-existing vertices.
 *   Verify that all incoming and outgoing edges are removed.
 *
 * vertices():
 *   Test empty graphs, graphs with vertices, and duplicate labels.
 *
 * sources():
 *   Test incoming edges to a vertex, including their weights.
 *   Test vertices with no incoming edges.
 *
 * targets():
 *   Test outgoing edges from a vertex, including their weights.
 *   Test vertices with no outgoing edges.
 *
 * All tests use emptyInstance() to obtain fresh graphs.
 */
public abstract class GraphInstanceTest {

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    // =========================
    // 1. CREATING A NEW GRAPH
    // =========================

    @Test
    public void testInitialVerticesEmpty() {
        Graph<String> graph = emptyInstance();

        assertEquals(Collections.emptySet(), graph.vertices());
    }

    @Test
    public void testTwoEmptyGraphsIndependent() {
        Graph<String> graph1 = emptyInstance();
        Graph<String> graph2 = emptyInstance();

        graph1.add("A");

        assertEquals(Collections.singleton("A"), graph1.vertices());
        assertEquals(Collections.emptySet(), graph2.vertices());
    }

    // =========================
    // 2. ADDING VERTICES
    // =========================

    @Test
    public void testAddVertex() {
        Graph<String> graph = emptyInstance();

        assertTrue(graph.add("A"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> graph = emptyInstance();

        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");

        assertEquals(expected, graph.vertices());
    }

    // =========================
    // 3. PREVENTING DUPLICATES
    // =========================

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();

        assertTrue(graph.add("A"));
        assertFalse(graph.add("A"));

        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    // =========================
    // 4. REMOVING VERTICES
    // =========================

    @Test
    public void testRemoveVertex() {
        Graph<String> graph = emptyInstance();

        graph.add("A");
        graph.add("B");

        assertTrue(graph.remove("A"));

        assertEquals(Collections.singleton("B"), graph.vertices());
    }

    @Test
    public void testRemoveNonExistingVertex() {
        Graph<String> graph = emptyInstance();

        graph.add("A");

        assertFalse(graph.remove("B"));

        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesConnectedEdges() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "B", 5);
        graph.set("B", "C", 10);
        graph.set("C", "A", 15);

        assertTrue(graph.remove("B"));

        assertEquals(0, graph.targets("A").getOrDefault("B", 0).intValue());
        assertEquals(0, graph.sources("C").getOrDefault("B", 0).intValue());

        assertFalse(graph.vertices().contains("B"));

        assertEquals(Collections.singletonMap("C", 15),
                graph.sources("A"));

        assertEquals(Collections.singletonMap("A", 15),
                graph.targets("C"));
    }

    // =========================
    // 5. ADDING AND UPDATING EDGES
    // =========================

    @Test
    public void testAddEdge() {
        Graph<String> graph = emptyInstance();

        assertEquals(0, graph.set("A", "B", 5));

        assertEquals(Integer.valueOf(5), graph.targets("A").get("B"));
    }

    @Test
    public void testSetAutomaticallyAddsVertices() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "B", 5);

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");

        assertEquals(expected, graph.vertices());
    }

    @Test
    public void testUpdateEdgeWeight() {
        Graph<String> graph = emptyInstance();

        assertEquals(0, graph.set("A", "B", 5));
        assertEquals(5, graph.set("A", "B", 10));

        assertEquals(Integer.valueOf(10), graph.targets("A").get("B"));
    }

    // =========================
    // 6. DELETING EDGES
    // =========================

    @Test
    public void testRemoveEdge() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "B", 5);

        assertEquals(5, graph.set("A", "B", 0));

        assertFalse(graph.targets("A").containsKey("B"));
        assertFalse(graph.sources("B").containsKey("A"));
    }

    @Test
    public void testRemoveNonExistingEdge() {
        Graph<String> graph = emptyInstance();

        assertEquals(0, graph.set("A", "B", 0));

        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // =========================
    // 7. CHECKING VERTICES
    // =========================

    @Test
    public void testVerticesAfterAddingAndRemoving() {
        Graph<String> graph = emptyInstance();

        graph.add("A");
        graph.add("B");
        graph.add("C");

        graph.remove("B");

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("C");

        assertEquals(expected, graph.vertices());
    }

    // =========================
    // 8. CHECKING EDGE SOURCES
    // =========================

    @Test
    public void testSources() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "C", 5);
        graph.set("B", "C", 10);
        graph.set("D", "C", 15);

        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 5);
        expected.put("B", 10);
        expected.put("D", 15);

        assertEquals(expected, graph.sources("C"));
    }

    @Test
    public void testSourcesOfVertexWithoutIncomingEdges() {
        Graph<String> graph = emptyInstance();

        graph.add("A");
        graph.add("B");

        assertEquals(Collections.emptyMap(), graph.sources("A"));
    }

    // =========================
    // 9. CHECKING EDGE TARGETS
    // =========================

    @Test
    public void testTargets() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "B", 5);
        graph.set("A", "C", 10);
        graph.set("A", "D", 15);

        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 5);
        expected.put("C", 10);
        expected.put("D", 15);

        assertEquals(expected, graph.targets("A"));
    }

    @Test
    public void testTargetsOfVertexWithoutOutgoingEdges() {
        Graph<String> graph = emptyInstance();

        graph.add("A");
        graph.add("B");

        assertEquals(Collections.emptyMap(), graph.targets("A"));
    }

    // =========================
    // 10. DIRECTED EDGE BEHAVIOR
    // =========================

    @Test
    public void testEdgesAreDirected() {
        Graph<String> graph = emptyInstance();

        graph.set("A", "B", 5);

        assertEquals(Integer.valueOf(5), graph.targets("A").get("B"));

        assertFalse(graph.targets("B").containsKey("A"));
        assertFalse(graph.sources("A").containsKey("B"));
    }


		@Test
		public void testSelfLoop() {
		
		    Graph<String> graph = emptyInstance();
		
		    assertEquals(0, graph.set("A", "A", 7));
		
		    assertEquals(Integer.valueOf(7),
		            graph.targets("A").get("A"));
		
		    assertEquals(Integer.valueOf(7),
		            graph.sources("A").get("A"));
		
		    assertEquals(1, graph.vertices().size());
		}

}
