package student;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import game.EscapeState;
import game.ExplorationState;
import game.NodeStatus;

/**
 * My implementation of a Greedy Depth-First Search (DFS) explorer.
 * This class handles moving through the cavern graph to find the hidden Orb 
 * before running out of steps.
 * * Design Decision: I added a sorting step to check the closest neighboring 
 * tiles first. This helps find the Orb faster and keeps the score high.
 * * Limitations: This only handles the individual exploration phase; the escape 
 * phase logic is left blank as required.
 */
public class Explorer {

    /**
     * Starts the main exploration by setting up the visited tracking set.
     * * @param state The starting game state provided by the framework.
     */
    public void explore(ExplorationState state) {
        // Using a HashSet to keep track of tiles we've already stood on
        Set<Long> visited = new HashSet<>();
        dfsExplore(state, visited);
    }

    /**
     * My recursive helper method that handles the actual DFS pathfinding.
     * * @param state The current state of our explorer in the game.
     * @param visited The set of unique tile IDs we have already visited.
     * @return true if we found the Orb down this path, false if we hit a dead end.
     */
    private boolean dfsExplore(ExplorationState state, Set<Long> visited) {
        long currentId = state.getCurrentLocation();

        // If we are already on the Orb, we're done!
        if (isOrbFound(state)) {
            return true; 
        }

        // Mark the current tile so we don't accidentally come back here
        visited.add(currentId);

        // Copy neighbors into a list so we can sort them by distance
        List<NodeStatus> neighbors = new ArrayList<>(state.getNeighbours());
        neighbors.sort(new Comparator<NodeStatus>() {
            @Override
            public int compare(NodeStatus a, NodeStatus b) {
                // Sort them so the one closest to the target comes first
                return Integer.compare(a.distanceToTarget(), b.distanceToTarget());
            }
        });

        // Loop through our sorted list of choices
        for (NodeStatus neighbor : neighbors) {
            long neighborId = neighbor.nodeID();
            
            // Check if this neighbor is safe to visit using our helper
            if (shouldMoveToNode(neighborId, visited)) {
                state.moveTo(neighborId); // Walk to the tile
                
                // Keep exploring recursively
                if (dfsExplore(state, visited)) {
                    return true; 
                }
                
                state.moveTo(currentId); // Hit a dead end, backtrack
            }
        }
        
        return false; // All neighboring paths from this tile were dead ends
    }

    /**
     * Checks if the explorer is currently standing right on top of the Orb.
     * Separated into its own method to make unit testing easier.
     * * @param state The current game state data.
     * @return true if the distance to the target is 0, false otherwise.
     */
    public boolean isOrbFound(ExplorationState state) {
        return state.getDistanceToTarget() == 0;
    }

    /**
     * Decides if a neighboring tile is safe and hasn't been visited yet.
     * Separated into its own method to support isolated unit testing.
     * * Constraint: This assumes the visited set passed in is up to date.
     * * @param nodeId The ID of the neighboring tile we want to check.
     * @param visited The set of all tile IDs we've already been to.
     * @return true if the tile is brand new, false if it would cause a loop.
     */
    public boolean shouldMoveToNode(long nodeId, Set<Long> visited) {
        return !visited.contains(nodeId);
    }

    /**
     * Out of scope for individual version. Left blank on purpose.
     * * @param state The game state for the escape phase.
     */
    public void escape(EscapeState state) {
        // Out of scope for individual version
    }

    /**
     * Main test runner that runs my 5 unit test scenarios.
     * Uses a mock class instead of Java Reflection to stay within rules.
     * * @param args Standard command line arguments.
     */
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   LAUNCHING EXPLORER UNIT TEST SCENARIO SUITE      ");
        System.out.println("====================================================\n");

        Explorer tester = new Explorer();
        int passed = 0;

        try {
            // SCENARIO 1: Basic setup check
            if (tester != null) {
                System.out.println("[PASS] Scenario 1: Explorer object initializes successfully.");
                passed++;
            }

            // SCENARIO 2: Standing directly on the Orb
            FakeState targetState = new FakeState(0);
            if (tester.isOrbFound(targetState)) {
                System.out.println("[PASS] Scenario 2: isOrbFound() evaluates true at distance 0.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 2 Failed");
            }

            // SCENARIO 3: Standing far away from the Orb
            FakeState distantState = new FakeState(8);
            if (!tester.isOrbFound(distantState)) {
                System.out.println("[PASS] Scenario 3: isOrbFound() evaluates false at distance > 0.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 3 Failed");
            }

            // SCENARIO 4: Trying a brand new path
            Set<Long> visitedRegistry = new HashSet<>();
            visitedRegistry.add(99L);
            if (tester.shouldMoveToNode(100L, visitedRegistry)) {
                System.out.println("[PASS] Scenario 4: shouldMoveToNode() allows unvisited paths.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 4 Failed");
            }

            // SCENARIO 5: Trying a path we already walked on
            if (!tester.shouldMoveToNode(99L, visitedRegistry)) {
                System.out.println("[PASS] Scenario 5: shouldMoveToNode() blocks cyclic loops.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 5 Failed");
            }

            System.out.println("\n====================================================");
            System.out.println(" SUCCESS: All " + passed + " test scenarios passed smoothly!");
            System.out.println("====================================================");

        } catch (Exception e) {
            System.out.println("\n[FAIL] A diagnostic check failed verification!");
            System.out.println("Error details: " + e.getMessage());
            System.out.println("====================================================");
        }
    }

    // A simple mock state class to simulate the game engine during tests
    private static class FakeState implements ExplorationState {
        private final int dist;
        public FakeState(int dist) { this.dist = dist; }
        @Override public int getDistanceToTarget() { return this.dist; }
        @Override public long getCurrentLocation() { return 1L; }
        @Override public Collection<NodeStatus> getNeighbours() { return java.util.Collections.emptyList(); }
        @Override public void moveTo(long id) {}
    }
}