/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }
    

    /*
     * Testing strategy for Vertex:
     * Test construction, label retrieval, adding outgoing
     * edges, updating weights, removing edges, and toString().
     */

    @Test
    public void testVertexConstructor() {
        Vertex vertex = new Vertex("A");

        assertEquals("A", vertex.getLabel());
        assertTrue(vertex.getTargets().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetTarget() {
        Vertex vertex = new Vertex("A");

        assertEquals(0, vertex.setTarget("B", 5));

        assertEquals(Integer.valueOf(5),
                vertex.getTargets().get("B"));
    }

    @Test
    public void testVertexUpdateTarget() {
        Vertex vertex = new Vertex("A");

        vertex.setTarget("B", 5);

        assertEquals(5, vertex.setTarget("B", 10));

        assertEquals(Integer.valueOf(10),
                vertex.getTargets().get("B"));
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex vertex = new Vertex("A");

        vertex.setTarget("B", 5);

        assertEquals(5, vertex.removeTarget("B"));

        assertTrue(vertex.getTargets().isEmpty());
    }

    @Test
    public void testVertexRemoveNonExistingTarget() {
        Vertex vertex = new Vertex("A");

        assertEquals(0, vertex.removeTarget("B"));
    }

    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("A");

        vertex.setTarget("B", 5);

        assertTrue(vertex.toString().contains("A"));
        assertTrue(vertex.toString().contains("B"));
        assertTrue(vertex.toString().contains("5"));
    }

    @Test
    public void testGraphToString() {
        Graph<String> graph = new ConcreteVerticesGraph();

        graph.set("A", "B", 5);
        graph.set("B", "C", 10);

        String result = graph.toString();

        assertTrue(result.contains("A -> B (5)"));
        assertTrue(result.contains("B -> C (10)"));
    }

    
}
