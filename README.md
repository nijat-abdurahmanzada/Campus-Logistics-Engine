# Campus Logistics and Emergency Dispatch Engine

CSCI 2304 Data Structures & Algorithms, Fall 2026, course project (version 1).

A deterministic, command-driven console simulation that dispatches campus service
vehicles to routine delivery requests and emergencies. All required data structures
(BST, linked lists, FIFO queue, binary heap, graph, Dijkstra) are implemented by us.

## 1. Team

| Name                 | Student ID |
| -------------------- | ---------- |
| Nijat Abdurahmanzada | 20584      |
| Faiq Tayibov         | 20472      |
| Murad Afandiyev      | 21148      |

Group: `Group 9`

### Contributions

| Member | Role | Files |
|--------|------|-------|
| Murad Afandiyev  | Models and basic structures (foundation) | `models/`: `CampusPackage`, `Vehicle`, `Request`, `RoutineRequest`, `EmergencyRequest`, `RequestStatus`, `RequestType`<br>`structures/`: `PackageBST`, `RoutineQueue`<br>`tests/`: `PackageBSTTest`, `RoutineQueueTest`, `RequestTest`<br>**Bonus B-4:** `models/ServiceWindow`, `structures/WindowScheduler`, `tests/ServiceWindowTest`, `sample/demo_b4.txt`<br>`run_tests.sh`, `run_tests.bat` |
| Nijat Abdurahmanzada | Vehicles, graph and routing | `structures/`: `VehicleList`, `AuditLog`<br>`graph/`: `Graph`, `Dijkstra`, `MinPriorityQueue`, `PathResult`<br>`models/`: `Edge`, `Node`<br>`tests/`: `VehicleListTest`, `DijkstraTest`, `MinPriorityQueueTest`<br>`sample/commands.txt` (campus map and reference scenario)<br>**Bonus B-2:** closed-road flag in `Edge`, `closeRoad`/`reopenRoad` in `Graph`, closed-road check in `Dijkstra`, `tests/RoadClosureTest`, `sample/demo_b2.txt` |
| Faiq Tayibov | Emergency queue, dispatcher and integration (core logic) | `structures/`: `EmergencyHeap`<br>`dispatcher/`: `Dispatcher`, `Assignment`<br>`cli/`: `CommandHandler` (all commands, including the bonus commands `CLOSE`, `REOPEN`, `WINDOW`, `REMOVE_WINDOW`, `WINDOWS`, `SCHEDULE`)<br>`utils/`: `IdValidator`<br>`tests/`: `EmergencyHeapTest`, `DispatcherTest`, `IntegrationTest`<br>`Main.java`, `README.md` |

## 2. Language and version
 
Java, **JDK 21** (the code uses `List.reversed()`, which needs Java 21 or newer).
Only the standard library is used for strings, I/O and testing.
 
## 3. Build and run
 
Run all commands from the project root (the folder that contains `Main.java`).
 
**Build (Windows, Linux and macOS):**
 
```
javac -d out Main.java cli/*.java dispatcher/*.java graph/*.java models/*.java structures/*.java utils/*.java
```
 
(On Windows `cmd`/PowerShell use backslashes: `cli\*.java dispatcher\*.java ...`.)
 
**Java version check.** The code needs JDK 21 or newer, and `javac` and `java` must come from the same JDK.
Check with `java -version` and `javac -version`. `run_tests.bat` and `run_tests.sh` look for a suitable JDK by
themselves (first the `java`/`javac` on `PATH`, then `JAVA_HOME`, then the usual install folders) and use it for the
whole run.
If you build by hand and the two versions differ (typical on Windows with an old Java 8 earlier in `PATH`), put the
JDK 21 `bin` folder at the **front** of `PATH`, for example in PowerShell:
 
```
$env:Path = "C:\Program Files\Java\jdk-21.0.10\bin;" + $env:Path
```
 
**Run interactively** (type commands, `EXIT` or end of input quits):
 
```
java -cp out Main
```
 
**Run a command file:**
 
| Shell | Command |
|-------|---------|
| Linux / macOS / cmd | `java -cp out Main < sample/commands.txt` |
| PowerShell | `Get-Content sample\commands.txt \| java -cp out Main` |
 
Sample inputs in `sample/`:
 
| File | Content |
|------|---------|
| `commands.txt` | Reference scenario from section 4 of the specification, errors, larger scenario |
| `demo_b2.txt` | Bonus B-2 demonstration (road closures) |
| `demo_b4.txt` | Bonus B-4 demonstration (greedy service windows) |

## 4. Command syntax

Commands are case-insensitive. Lines that are empty or start with `#` are ignored.
Every command that is not blank or a comment (including rejected ones) is recorded in the audit log.

| Command                                              | Meaning                                                                             |
| ---------------------------------------------------- | ----------------------------------------------------------------------------------- |
| `BUILDING <name>`                                    | Add a building (graph vertex)                                                       |
| `ROAD <from> <to> <weight>`                          | Add an undirected road, or update its weight if it exists                           |
| `VEHICLE <id> <location> <ROUTINE\|EMERGENCY\|BOTH>` | Add an available vehicle at a building                                              |
| `REMOVE_VEHICLE <id>`                                | Remove a vehicle (not allowed while it is busy)                                     |
| `PACKAGE <id> <destination> [description]`           | Add a package                                                                       |
| `DELETE_PACKAGE <id>`                                | Delete a package (not allowed while a pending or assigned request uses it)          |
| `ROUTINE <requestId> <packageId>`                    | Submit a routine request for a package                                              |
| `EMERGENCY <requestId> <destination> <urgency 1-5>`  | Submit an emergency request                                                         |
| `DISPATCH`                                           | Assign one pending request to one vehicle, or report that no assignment is possible |
| `COMPLETE <requestId>`                               | Finish an assigned request; the vehicle becomes available at the destination        |
| `CANCEL <requestId>`                                 | Cancel a pending request                                                            |
| `SHOW_REQUEST <requestId>`                           | Show one request                                                                    |
| `REQUESTS`                                           | Show all requests                                                                   |
| `QUEUES`                                             | Show pending emergencies (priority order) and pending routine requests (FIFO order) |
| `VEHICLES`                                           | Show all vehicles                                                                   |
| `PACKAGES`                                           | Show all packages in ID order                                                       |
| `ROUTE <from> <to>`                                  | Show the shortest route and its cost (Dijkstra)                                     |
| `LOG`                                                | Show the audit log                                                                  |
| `HELP`                                               | List commands                                                                       |
| `EXIT`                                               | Quit                                                                                |
| `CLOSE <from> <to>`                                  | **Bonus B-2:** close a road                                                         |
| `REOPEN <from> <to>`                                 | **Bonus B-2:** reopen a closed road                                                 |
| `WINDOW <vehicleId> <windowId> <start> <end>`        | **Bonus B-4:** add a service window for a vehicle                                   |
| `REMOVE_WINDOW <windowId>`                           | **Bonus B-4:** remove a service window                                              |
| `WINDOWS <vehicleId>`                                | **Bonus B-4:** list a vehicle's service windows                                     |
| `SCHEDULE <vehicleId>`                               | **Bonus B-4:** show the maximum set of non-overlapping windows                      |

## 5. IDs, duplicates and errors

- **ID format.** `V1`, `P1`, `R1`, `E1`, `W1`. The prefix is optional (`1` works) and case-insensitive.
  IDs are positive integers; `0`, negative numbers, non-digits and numbers that are too large are rejected.
- **Request IDs are shared** between routine (`R`) and emergency (`E`) requests, so one number belongs to
  exactly one request. The specification's `E1` is therefore written `E2` in `sample/commands.txt`
  (because `R1` already uses number 1). Using the wrong prefix for an existing request
  (for example `COMPLETE R2` when request 2 is an emergency) is rejected.
- **Duplicates.** A duplicate building, vehicle, package, request or window ID is rejected with an `ERROR` message
  and nothing changes.
- **Names.** Building names are single words and case-sensitive (`A` and `a` are different buildings).
- **Arrival order.** Each accepted request gets an increasing arrival number (shared by routine and emergency requests).
- **Errors never crash the program.** Malformed input (missing or non-numeric arguments, unknown commands,
  unknown buildings, illegal state changes, negative weights, self-loops) prints `ERROR: <reason>` and the
  program continues. Output is deterministic: the same input always produces the same output.

## 6. Simulation rules

- **Request states:** `PENDING -> ASSIGNED -> COMPLETED`, and `PENDING -> CANCELLED`. Every other change is rejected.
- **Vehicle states:** `available` / `busy`.
- **DISPATCH** picks, in this order:
  1. the highest-priority emergency that some eligible available vehicle can reach
     (urgency descending, then arrival ascending);
  2. otherwise the earliest-arriving routine request that some eligible available vehicle can reach.

  Requests that no vehicle can serve right now are skipped and stay pending in their original order.
  For the chosen request the vehicle with the **shortest route** is used; equal costs are broken by the smaller vehicle ID.
  If nothing can be assigned the output is `No assignment possible.`

- **COMPLETE** frees the vehicle and moves it to the request's destination.
- **CANCEL** works only for pending requests and removes them from the queue or heap.
- **Routes.** Roads are undirected with non-negative integer travel times. Routes are computed on demand with
  Dijkstra's algorithm and return both the path and the cost. An unreachable destination prints
  `No route from X to Y.`

## 7. Reference scenario

Map: A-B 2, B-C 3, A-C 8, C-D 2, B-D 7. V1 starts at A. Package P1 goes to C. R1 is a routine request for P1,
then an emergency to D with urgency 5 arrives (written `E2` because request numbers are shared).

```
BUILDING A
BUILDING B
BUILDING C
BUILDING D
ROAD A B 2
ROAD B C 3
ROAD A C 8
ROAD C D 2
ROAD B D 7
VEHICLE V1 A BOTH
PACKAGE P1 C Lab books
ROUTINE R1 P1
EMERGENCY E2 D 5
DISPATCH          -> E2 assigned to V1. Route: A-B-C-D. Cost: 7.
COMPLETE E2       -> V1 is now available at D; R1 remains pending
```

## 8. Data structures and algorithms (all implemented by us)

| Requirement              | Implementation                                                                                                                              |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------- |
| FR-2.1 Package index     | `structures/PackageBST.java`, binary search tree keyed by package ID (insert, find, delete with empty, leaf, one-child and two-child cases) |
| FR-2.2 Vehicle roster    | `structures/VehicleList.java`, doubly linked list (insert, lookup by ID, status update, delete)                                             |
| FR-3.1 Routine queue     | `structures/RoutineQueue.java`, linked FIFO queue (enqueue, dequeue, peek, cancel)                                                          |
| FR-3.2 Emergency queue   | `structures/EmergencyHeap.java`, binary heap (urgency descending, arrival ascending)                                                        |
| FR-3.3 Dispatcher        | `dispatcher/Dispatcher.java`                                                                                                                |
| FR-4.1 Graph and routing | `graph/Graph.java` (adjacency list), `graph/Dijkstra.java`, `graph/MinPriorityQueue.java`                                                   |
| FR-5.1 Audit log         | `structures/AuditLog.java`, append-only doubly linked list with event numbers                                                               |
| FR-1.1 Interface         | `Main.java`, `cli/CommandHandler.java`, `utils/IdValidator.java`                                                                            |

Ordinary arrays and `java.util.ArrayList`/`HashMap` are used only as raw storage (for example the array behind
the heap and the vertex-to-edge-list map of the adjacency list). No ready-made tree, queue, heap, graph or
linked-list classes and no external algorithm libraries are used.

## 9. Claimed bonuses

We claim **B-2** and **B-4** (two extensions).

### B-2 Dynamic road closures

- Commands: `CLOSE <from> <to>`, `REOPEN <from> <to>`. Routes are recomputed on demand (`ROUTE`, `DISPATCH`).
- A closed road stays in the graph but Dijkstra never uses it. Roads are undirected, so closing `B C` also closes `C B`.
- `ROAD` on an existing closed road only updates its weight; the road stays closed (the output says so).
- Closing a road does not interrupt vehicles that are already assigned. Pending requests that become unreachable
  are skipped by `DISPATCH` and served after the road is reopened.
- Errors: unknown building, no such road, closing a road that is already closed, reopening a road that is not closed.
- Demonstration: `java -cp out Main < sample/demo_b2.txt`
- Tests: `tests/RoadClosureTest.java`

### B-4 Greedy service windows

- Commands: `WINDOW`, `REMOVE_WINDOW`, `WINDOWS`, `SCHEDULE` (see section 4). Windows belong to one vehicle.
- `SCHEDULE <vehicleId>` selects the maximum number of non-overlapping windows with the earliest-finish-time greedy
  algorithm. Sorting is our own insertion sort.
- **Endpoint rule:** a window is the half-open interval `[start, end)`. A window may start exactly when the previous
  one ends, so `[1-3]` and `[3-5]` are compatible while `[1-4]` and `[3-5]` overlap.
- **Tie rule:** windows are processed by end time ascending; windows with the same end time are processed by window ID
  ascending, so the smaller ID wins.
- Validation: `start >= 0` and `end > start`; window IDs are unique across all vehicles; the vehicle must exist.
  Removing a vehicle also removes its windows.
- Demonstration: `java -cp out Main < sample/demo_b4.txt`
- Tests: `tests/ServiceWindowTest.java` (includes a comparison with brute force on 200 random sets)

## 10. Tests

One command builds everything and runs every test class:

| Shell                       | Command           |
| --------------------------- | ----------------- |
| Linux / macOS               | `bash run_tests.sh` |
| Windows (cmd or PowerShell) | `run_tests.bat`   |

The script prints each test class and ends with `ALL TESTS PASSED`, or lists the failed classes and exits with a
non-zero code. A single test class can be run after building with `java -cp out tests.<ClassName>`.

| Test class             | Covers                                                                                |
| ---------------------- | ------------------------------------------------------------------------------------- |
| `PackageBSTTest`       | BST insert, find, delete (empty, leaf, one-child, two-child), duplicates              |
| `VehicleListTest`      | linked list insert, lookup, status update, delete                                     |
| `RoutineQueueTest`     | FIFO order, empty queue, cancellation                                                 |
| `EmergencyHeapTest`    | priority order, equal priorities, empty heap, removal                                 |
| `MinPriorityQueueTest` | the heap used by Dijkstra                                                             |
| `DijkstraTest`         | shortest routes, unreachable vertices, invalid input                                  |
| `RequestTest`          | request creation and legal/illegal state transitions                                  |
| `DispatcherTest`       | dispatch ordering and ties, skipping unserviceable requests, completion, cancellation |
| `IntegrationTest`      | end-to-end command scenarios, duplicate IDs, malformed input, audit log, determinism  |
| `RoadClosureTest`      | bonus B-2                                                                             |
| `ServiceWindowTest`    | bonus B-4                                                                             |

## 11. Project layout

```
Main.java              entry point (reads commands from standard input)
cli/                   CommandHandler: parses commands and formats output
dispatcher/            Dispatcher and Assignment
graph/                 Graph, Dijkstra, MinPriorityQueue, PathResult
models/                Request types, Vehicle, CampusPackage, Edge, ServiceWindow, ...
structures/            PackageBST, VehicleList, RoutineQueue, EmergencyHeap, AuditLog, WindowScheduler
utils/                 IdValidator
tests/                 test classes
sample/                sample inputs
run_tests.sh           test runner (Linux / macOS)
run_tests.bat          test runner (Windows)
```

