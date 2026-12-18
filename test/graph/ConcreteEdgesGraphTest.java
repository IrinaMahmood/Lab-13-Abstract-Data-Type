/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }
    

    /*
     * Testing strategy for Edge:
     * Test valid construction, getters, toString(),
     * and invalid constructor arguments.
     */

    @Test
    public void testEdgeConstructorAndGetters() {
        Edge edge = new Edge("A", "B", 10);

        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(10, edge.getWeight());
    }

    @Test
    public void testEdgeToString() {
        Edge edge = new Edge("A", "B", 10);

        assertEquals("A -> B (10)", edge.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -5);
    }

    @Test
    public void testEdgeZeroWeight() {
        Edge edge = new Edge("A", "B", 0);

        assertEquals(0, edge.getWeight());
    }

    @Test
    public void testGraphToString() {
        Graph<String> graph = new ConcreteEdgesGraph();

        graph.set("A", "B", 5);
        graph.set("B", "C", 10);

        String result = graph.toString();

        assertTrue(result.contains("A -> B (5)"));
        assertTrue(result.contains("B -> C (10)"));
    }

    
}
