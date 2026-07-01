package student;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import game.EscapeState;
import game.ExplorationState;
import game.NodeStatus;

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
     * * @param state The current state of the explorer.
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
     * Escape from the cavern before the ceiling collapses, trying to collect as much
     * gold as possible along the way. Your solution must ALWAYS escape before time runs
     * out, and this should be prioritized above collecting gold.
     * <p>
     * You now have access to the entire underlying graph, which can be accessed through EscapeState.
     * getCurrentNode() and getExit() will return you Node objects of interest, and getVertices()
     * will return a collection of all nodes on the graph.
     * <p>
     * Note that time is measured entirely in the number of steps taken, and for each step
     * the time remaining is decremented by the weight of the edge taken. You can use
     * getTimeRemaining() to get the time still remaining, pickUpGold() to pick up any gold
     * on your current tile (this will fail if no such gold exists), and moveTo() to move
     * to a destination node adjacent to your current node.
     * <p>
     * You must return from this function while standing at the exit. Failing to do so before time
     * runs out or returning from the wrong location will be considered a failed run.
     * <p>
     * You will always have enough time to escape using the shortest path from the starting
     * position to the exit, although this will not collect much gold.
     *
     * @param state the information available at the current state
     */
    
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
}
