
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Graph implementation using a list of Vertex objects.
 *
 * Abstraction Function:
 * Each Vertex represents one graph vertex.
 * Its target map represents all outgoing directed edges
 * and their corresponding weights.
 *
 * Representation Invariant:
 * 1. vertices is not null.
 * 2. Every Vertex is non-null.
 * 3. All vertex labels are unique.
 * 4. Every edge target exists in the graph.
 * 5. All stored edge weights are positive.
 *
 * Rep Exposure:
 * The vertices list is private.
 * Vertex objects are not returned to clients.
 * Observer methods return defensive copies or
 * unmodifiable collections.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /** Creates an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {

        assert vertices != null;

        Set<String> labels = new HashSet<>();

        for (Vertex vertex : vertices) {

            assert vertex != null;

            vertex.checkRep();

            assert labels.add(vertex.getLabel());
        }

        for (Vertex vertex : vertices) {

            for (Map.Entry<String, Integer> edge :
                    vertex.getTargets().entrySet()) {

                assert labels.contains(edge.getKey());
                assert edge.getValue() != null;
                assert edge.getValue() > 0;
            }
        }
    }

    /**
     * Finds a vertex by its label.
     *
     * @return the matching vertex, or null if not found
     */
    private Vertex find(String label) {

        for (Vertex vertex : vertices) {

            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }

        return null;
    }

    @Override
    public boolean add(String vertex) {

        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }

        if (find(vertex) != null) {
            return false;
        }

        vertices.add(new Vertex(vertex));

        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {

        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("Invalid edge");
        }

        Vertex sourceVertex = find(source);

        // Weight zero removes an existing edge.
        // It does not create any new vertices.

        if (weight == 0) {

            if (sourceVertex == null) {
                return 0;
            }

            int previousWeight =
                    sourceVertex.removeTarget(target);

            checkRep();
            return previousWeight;
        }

        // Create the source vertex if necessary.

        if (sourceVertex == null) {

            sourceVertex = new Vertex(source);
            vertices.add(sourceVertex);
        }

        /*
         * Find the target AFTER adding the source.
         * This is important for self-loops such as A -> A.
         * If source and target are equal, find() returns
         * the source vertex instead of creating a duplicate.
         */

        Vertex targetVertex = find(target);

        if (targetVertex == null) {
            vertices.add(new Vertex(target));
        }

        // Add or update the outgoing edge.

        int previousWeight =
                sourceVertex.setTarget(target, weight);

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {

        if (vertex == null) {
            throw new IllegalArgumentException("Vertex cannot be null");
        }

        Vertex removed = find(vertex);

        if (removed == null) {
            return false;
        }

        // Remove the vertex itself.

        vertices.remove(removed);

        // Remove all incoming edges to this vertex.

        for (Vertex remaining : vertices) {
            remaining.removeTarget(vertex);
        }

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {

        Set<String> result = new HashSet<>();

        for (Vertex vertex : vertices) {
            result.add(vertex.getLabel());
        }

        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {

        if (target == null) {
            throw new IllegalArgumentException("Target cannot be null");
        }

        Map<String, Integer> result = new HashMap<>();

        for (Vertex vertex : vertices) {

            Integer weight = vertex.getTargets().get(target);

            if (weight != null) {
                result.put(vertex.getLabel(), weight);
            }
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {

        if (source == null) {
            throw new IllegalArgumentException("Source cannot be null");
        }

        Vertex vertex = find(source);

        if (vertex == null) {
            return Collections.emptyMap();
        }

        return Collections.unmodifiableMap(
                new HashMap<>(vertex.getTargets()));
    }

    /**
     * Returns a human-readable representation of the graph.
     */
    @Override
    public String toString() {

        List<String> vertexList = new ArrayList<>(vertices());

        Collections.sort(vertexList);

        List<String> edgeList = new ArrayList<>();

        for (Vertex vertex : vertices) {

            for (Map.Entry<String, Integer> edge :
                    vertex.getTargets().entrySet()) {

                edgeList.add(
                        vertex.getLabel() + " -> "
                        + edge.getKey() + " ("
                        + edge.getValue() + ")");
            }
        }

        Collections.sort(edgeList);

        return "Vertices: " + vertexList
                + ", Edges: " + edgeList;
    }
}


/**
 * Mutable representation of a graph vertex.
 *
 * Abstraction Function:
 * A Vertex represents a graph vertex identified by label.
 * Its targets map represents outgoing directed edges,
 * where keys are target labels and values are weights.
 *
 * Representation Invariant:
 * 1. label is non-null.
 * 2. targets is non-null.
 * 3. All target labels are non-null.
 * 4. All stored edge weights are positive.
 *
 * Rep Exposure:
 * All fields are private.
 * The label is an immutable String.
 * The targets map is never directly returned.
 * getTargets() returns an unmodifiable defensive copy.
 */
class Vertex {

    private final String label;

    private final Map<String, Integer> targets = new HashMap<>();

    /**
     * Creates a vertex with no outgoing edges.
     *
     * @param label vertex label
     */
    public Vertex(String label) {

        if (label == null) {
            throw new IllegalArgumentException("Label cannot be null");
        }

        this.label = label;

        checkRep();
    }

    /** Checks the representation invariant. */
    void checkRep() {

        assert label != null;
        assert targets != null;

        for (Map.Entry<String, Integer> edge :
                targets.entrySet()) {

            assert edge.getKey() != null;
            assert edge.getValue() != null;
            assert edge.getValue() > 0;
        }
    }

    /** Returns the vertex label. */
    public String getLabel() {
        return label;
    }

    /**
     * Adds or updates an outgoing edge.
     *
     * @param target target vertex label
     * @param weight positive edge weight
     * @return previous weight, or zero if no previous edge existed
     */
    public int setTarget(String target, int weight) {

        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("Invalid edge");
        }

        Integer previous = targets.put(target, weight);

        checkRep();

        return previous == null ? 0 : previous;
    }

    /**
     * Removes an outgoing edge.
     *
     * @param target target vertex label
     * @return previous weight, or zero if no edge existed
     */
    public int removeTarget(String target) {

        Integer previous = targets.remove(target);

        checkRep();

        return previous == null ? 0 : previous;
    }

    /**
     * Returns an unmodifiable defensive copy of outgoing edges.
     */
    public Map<String, Integer> getTargets() {

        return Collections.unmodifiableMap(
                new HashMap<>(targets));
    }

    /** Returns a readable representation of this vertex. */
    @Override
    public String toString() {

        return label + " -> " + targets;
    }
}
