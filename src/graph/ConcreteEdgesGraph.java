
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Graph implementation using a set of vertices and a list of edges.
 *
 * Abstraction Function:
 * The graph consists of all labels in vertices and all directed,
 * weighted edges stored in edges.
 *
 * Representation Invariant:
 * 1. vertices and edges are not null.
 * 2. All vertex labels are non-null.
 * 3. Every edge is non-null.
 * 4. Every edge connects two existing vertices.
 * 5. Every graph edge has a positive weight.
 * 6. No duplicate source-target pairs exist.
 *
 * Rep Exposure:
 * Both representation fields are private.
 * Edge is immutable.
 * Observer methods return defensive copies or unmodifiable collections.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /** Creates an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;

        for (String vertex : vertices) {
            assert vertex != null;
        }

        for (int i = 0; i < edges.size(); i++) {
            Edge edge = edges.get(i);

            assert edge != null;
            edge.checkRep();
            assert vertices.contains(edge.getSource());
            assert vertices.contains(edge.getTarget());
            assert edge.getWeight() > 0;

            for (int j = i + 1; j < edges.size(); j++) {
                Edge other = edges.get(j);

                assert !(edge.getSource().equals(other.getSource())
                        && edge.getTarget().equals(other.getTarget()));
            }
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }

        boolean added = vertices.add(vertex);

        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {

        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("Invalid edge");
        }

        Edge oldEdge = null;

        for (Edge edge : edges) {
            if (edge.getSource().equals(source)
                    && edge.getTarget().equals(target)) {
                oldEdge = edge;
                break;
            }
        }

        int previousWeight = 0;

        if (oldEdge != null) {
            previousWeight = oldEdge.getWeight();
            edges.remove(oldEdge);
        }

        // Weight zero removes the edge.
        // It does not create new vertices.
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);

            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {

        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }

        if (!vertices.remove(vertex)) {
            return false;
        }

        Iterator<Edge> iterator = edges.iterator();

        while (iterator.hasNext()) {
            Edge edge = iterator.next();

            if (edge.getSource().equals(vertex)
                    || edge.getTarget().equals(vertex)) {
                iterator.remove();
            }
        }

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(
                new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {

        if (target == null) {
            throw new IllegalArgumentException("Target cannot be null");
        }

        Map<String, Integer> result = new HashMap<>();

        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {

        if (source == null) {
            throw new IllegalArgumentException("Source cannot be null");
        }

        Map<String, Integer> result = new HashMap<>();

        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }

        return Collections.unmodifiableMap(result);
    }

    /**
     * Returns a human-readable representation of the graph.
     */
    @Override
    public String toString() {

        List<String> vertexList = new ArrayList<>(vertices);
        Collections.sort(vertexList);

        List<String> edgeList = new ArrayList<>();

        for (Edge edge : edges) {
            edgeList.add(edge.toString());
        }

        Collections.sort(edgeList);

        return "Vertices: " + vertexList
                + ", Edges: " + edgeList;
    }
}


/**
 * Immutable representation of a directed weighted edge.
 *
 * Abstraction Function:
 * An Edge represents a directed connection from source
 * to target with the specified weight.
 *
 * Representation Invariant:
 * source and target are non-null.
 * weight is non-negative.
 *
 * Rep Exposure:
 * All fields are private and final.
 * String and int values are immutable or primitive.
 * No mutable references are exposed.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    /**
     * Creates a new edge.
     */
    public Edge(String source, String target, int weight) {

        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("Invalid edge");
        }

        this.source = source;
        this.target = target;
        this.weight = weight;

        checkRep();
    }

    /** Checks the edge representation invariant. */
    void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    /** Returns the source vertex. */
    public String getSource() {
        return source;
    }

    /** Returns the target vertex. */
    public String getTarget() {
        return target;
    }

    /** Returns the edge weight. */
    public int getWeight() {
        return weight;
    }

    /** Returns the edge in readable format. */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
