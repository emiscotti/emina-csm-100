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
 * Heuristic-Guided Depth-First Search (Greedy DFS) explorer
 * Including built-in scenario unit testing 
 */

public class Explorer {

    /**
     * Explore the cavern, trying to find the orb in as few steps as possible.
     * Once you find the orb, you must return from the function in order to pick
     * it up. If you continue to move after finding the orb rather
     * than returning, it will not count.
     * If you return from this function while not standing on top of the orb,
     * it will count as a failure.
     * <p>
     * There is no limit to how many steps you can take, but you will receive
     * a score bonus multiplier for finding the orb in fewer steps.
     * <p>
     * At every step, you only know your current tile's ID and the ID of all
     * open neighbor tiles, as well as the distance to the orb at each of these tiles
     * (ignoring walls and obstacles).
     * <p>
     * To get information about the current state, use functions
     * getCurrentLocation(),
     * getNeighbours(), and
     * getDistanceToTarget()
     * in ExplorationState.
     * You know you are standing on the orb when getDistanceToTarget() is 0.
     * <p>
     * Use function moveTo(long id) in ExplorationState to move to a neighboring
     * tile by its ID. Doing this will change state to reflect your new position.
     * <p>
     * A suggested first implementation that will always find the orb, but likely won't
     * receive a large bonus multiplier, is a depth-first search.
     *
     * @param state the information available at the current state
     */
    public void explore(ExplorationState state) {
        // keeping track of where we have been so we no there is no walk in circles
        Set<Long> visited = new HashSet<>();
        
        // starting our recursive Depth-First Search exploration
        dfsExplore(state, visited);
    }
    /**
     * recursive helper method for performing a Depth-First Search
     * @param state The current state of the explorer.
     * @param visited set of tile IDs that have already been visited
     * @return true if the Orb found down this path, false otherwise
     */
    private boolean dfsExplore(ExplorationState state, Set<Long> visited) {
        long currentId = state.getCurrentLocation();

                // Refactored, using the new helper method to check for the Orb
        if (isOrbFound(state)) {
            return true; 
        }

        // marking our current tile as visited
        visited.add(currentId);

        // I CHANGED AREA, Neighbor sorting logic is added
        // here converting the collection of neighbors to a list so we can sort them
        List<NodeStatus> neighbors = new ArrayList<>(state.getNeighbours());
        
        // sorting neighbors as closest to the Orb first (Heuristic Optimization)
        neighbors.sort(new Comparator<NodeStatus>() {
            @Override
            public int compare(NodeStatus a, NodeStatus b) {
                return Integer.compare(a.distanceToTarget(), b.distanceToTarget());
            }
        });

        // here looping through our optimized list of neighbors
        for (NodeStatus neighbor : neighbors) {

             long neighborId = neighbor.nodeID();
            
             // Refactored, using the new helper method to check if the node is safe to visit
            if (shouldMoveToNode(neighborId, visited)) {
                
                // physically move the explorer to the neighbor's tile
                state.moveTo(neighborId);
                
                // recursively look for the orb from this new tile
                if (dfsExplore(state, visited)) {
                    return true; // found the orb, exit the recursion
                }
                
                // if dfsExplore returned false, this path was a dead end
                // must physically walk the explorer back to the current tile
                state.moveTo(currentId);
            }
        }
        
        // all paths from this tile were dead ends
        return false;
    }
    /**
     * Helper Method 1: Checks if the explorer is currently standing on the Orb.
     * Extracted to support isolated unit testing.
     */
    public boolean isOrbFound(ExplorationState state) {
        return state.getDistanceToTarget() == 0;
    }

    /**
     * Helper Method 2: Determines if a neighboring node is safe and unvisited.
     * Extracted to support isolated unit testing.
     */
    public boolean shouldMoveToNode(long nodeId, Set<Long> visited) {
        return !visited.contains(nodeId);
    }

    public void escape(EscapeState state) {
        //TODO: Escape from the cavern before time runs out. This is not required for individual assignment
    }

    /**
     * Directly runs the 5 structural unit testing scenarios requested by the spec.
     */
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("LAUNCHING UNIT TEST SCENARIO");
        System.out.println("====================================================\n");

        Explorer tester = new Explorer();
        int passed = 0;

        try {
            // SCENARIO 1: Instantiation Check
            if (tester != null) {
                System.out.println("[PASS] Scenario 1: Explorer object initializes successfully.");
                passed++;
            }

            // SCENARIO 2: standing directly on top of the Orb
            FakeState targetState = new FakeState(0);
            if (tester.isOrbFound(targetState)) {
                System.out.println("[PASS] Scenario 2: isOrbFound() evaluates true at distance 0.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 2 Failed");
            }

            // SCENARIO 3: standing far away from the Orb
            FakeState distantState = new FakeState(8);
            if (!tester.isOrbFound(distantState)) {
                System.out.println("[PASS] Scenario 3: isOrbFound() evaluates false at distance > 0.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 3 Failed");
            }

            // SCENARIO 4: Testing an unvisited tile path
            Set<Long> visitedRegistry = new HashSet<>();
            visitedRegistry.add(99L);
            if (tester.shouldMoveToNode(100L, visitedRegistry)) {
                System.out.println("[PASS] Scenario 4: shouldMoveToNode() allows unvisited paths.");
                passed++;
            } else {
                throw new RuntimeException("Scenario 4 Failed");
            }

            // SCENARIO 5: Testing a tile path we have already visited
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

    // Mock object infrastructure to simulate game states easily inside tests
    private static class FakeState implements ExplorationState {
        private final int dist;
        FakeState(int dist) { this.dist = dist; }
        @Override public int getDistanceToTarget() { return this.dist; }
        @Override public long getCurrentLocation() { return 1L; }
        @Override public Collection<NodeStatus> getNeighbours() { return java.util.Collections.emptyList(); }
        @Override public void moveTo(long id) {}
    }
}