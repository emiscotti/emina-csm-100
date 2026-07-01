# Temple of Gloom - Cavern Exploration Report

### 🔗 Project Management Board

- **Public Trello Link:** [\[EmiBu\]](https://trello.com/invite/b/6a445c9b90e833a5e0693f00/ATTI41df9fda85575fc8d30e7d736616be0c48399A4B/temple-of-gloom-individual-coursework)

---

## 1. How the Pathfinding Works (The Strategy)

The exploration algorithm operates through an optimized Greedy Depth First Search (DFS) so that it can navigate the maps safely and achieve a high score.

Loop Prevention - It uses a `HashSet` to record every visited tile ID. As a result the explorer does not move in infinite circles.
Smart Sorting (Heuristic): For every movement, the code sorts adjacent tiles using a custom `Comparator` instead of choosing paths at random. It treats paths with the shortest distance to the Orb (`distanceToTarget()`) as more important, which maintains the score multiplier at a level between 1.25x and 1.30x.

- Clean Backtracking - If the explorer reaches a point where no further movement is possible, it uses recursion to return to the last junction in an efficient manner.

---

## 2. Code Structure & Testing Design

To ensure the code is organized and modular, the main loop is now multiple smaller parts that allow for automated testing

1. `isOrbFound(ExplorationState)` - This checks if the explorer is at the same location as the target.
2. `shouldMoveToNode(long, Set<Long>)` - This decides if a neighboring tile is in a state that allows for a safe visit.

### Why this design matters

By placing those rules into separate, public methods, the project includes a lightweight testing suite at the bottom of the file. Because of this structure, we can run 5 automated unit test scenarios using mock objects. And this approach allows for testing without the use of Java Reflection mechanics.

---

## 3. How to Run the Project

This project is in a state where it is verified to compile and run on **Java 21 (Eclipse Adoptium JDK-21)**.

### Run the 5 Automated Unit Tests (PowerShell):

```powershell
& 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot\bin\java.exe' '@C:\Users\emiho\AppData\Local\Temp\cp_8ao60x0h5jbp0xldosqut0609.argfile' 'student.Explorer'
```
