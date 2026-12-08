# Priority-Based Task Manager

🇹🇷 [Türkçe](README.md) | 🇬🇧 English

A console-based task manager built for a Data Structures course.
Tasks are managed by priority (Low / Medium / High / Critical) and deadline.
The goal of the project is to implement a **Binary Max Heap, Priority Queue, Hash Map and Linked List**
from scratch, use them together on a real problem, and demonstrate their time complexities.

> The data structures do **not** use `java.util` collections (`ArrayList`, `HashMap`, `PriorityQueue`, `LinkedList`).
> Only interfaces such as `Comparator` / `Predicate` and `java.time.LocalDate` are used.

---

## Running

Requirement: JDK 17+ (no external libraries).

```bash
./build.sh run           # desktop GUI, starts empty
./build.sh demo          # GUI with 7 sample tasks
./build.sh console       # console menu
./build.sh console-demo  # console menu with 7 sample tasks
./build.sh test          # run all unit tests (42 tests)
./build.sh clean         # delete build output
```

Manually:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out taskmanager.Main --demo             # GUI
java -cp out taskmanager.Main --console --demo   # console
```

If no display is available, the program automatically starts in console mode.

## Desktop interface (Swing)

![Priority-Based Task Manager GUI](docs/screenshot.png)

- **Top banner:** the task at the root of the heap, i.e. the highest-priority task (`peek`, O(1)). Its color follows the priority; clicking it selects that task.
- **Active / History tabs:** active tasks and the history of completed tasks (linked list, newest to oldest).
- **Sorting:** Priority + deadline, Deadline + priority or ID; all done with our own heap sort.
- **Find by ID:** hash map lookup; if the task is completed, the History tab is opened.
- **Colors:** Critical red, High orange, Medium amber, Low green. Overdue tasks red, tasks due today orange.
- **Buttons:** New Task, Edit, Details, Complete, Delete (asks for confirmation), Complete Top Priority (`extractMax`).
- **Form:** title is required, priority from a drop-down, date picker (`yyyy-MM-dd`); warns if the date is in the past.
- **Shortcuts:** double-click / Enter to edit, Delete to delete, ⌘N (Ctrl+N) new task, ⌘D complete, ⌘⇧D complete top priority.

## Features

The table uses the console menu numbers; the GUI buttons call the same operations.

| # | Menu option | Data structure used | Complexity |
|---|---|---|---|
| 1 | Create a task (title, description, priority, deadline) | HashMap.put + Heap.insert | O(log n) |
| 2 | List tasks (by ID) | HashMap.values + Heap Sort | O(n log n) |
| 3 | Show highest-priority task | Heap.peek | **O(1)** |
| 4 | Search by ID | HashMap.get (active) → LinkedList (history) | **O(1)** avg. / O(m) history |
| 5 | Update a task | HashMap.get + Heap remove/insert | O(1) / O(n)* |
| 6 | Delete a task | HashMap.remove + Heap.removeAt | O(n)* |
| 7 | Mark as completed | HashMap + Heap + LinkedList.addFirst | O(n)* |
| 8 | Complete highest-priority task | Heap.extractMax + LinkedList.addFirst | O(log n) |
| 9 | Completed task history | LinkedList traversal | O(m) |
| 10 | Sort by priority + deadline | Heap Sort (on a copy) | O(n log n) |
| 11 | Sort by deadline + priority | Heap Sort (different Comparator) | O(n log n) |

\* Finding a specific element in a heap is O(n); see [Design decisions](#design-decisions).

In console mode, after each operation a control panel asks whether to continue: `y` (yes) shows the menu again, `n` (no) exits.

## Project structure

```
src/taskmanager/
├── Main.java                     Entry point (--demo, --console)
├── model/
│   ├── Priority.java             LOW(1) MEDIUM(2) HIGH(3) CRITICAL(4)
│   ├── Task.java                 Task model + validation
│   └── TaskComparators.java      Heap ordering rules
├── ds/                           ← our own data structures
│   ├── MaxHeap.java              Generic binary max heap
│   ├── PriorityQueue.java        Task PQ (MaxHeap inside)
│   ├── TaskHashMap.java          Separate-chaining hash map
│   └── CompletedTaskList.java    Singly linked list
├── service/
│   └── TaskManager.java          Business logic, keeps the structures in sync
└── ui/
    ├── ConsoleMenu.java          Console menu, input validation
    ├── DateInput.java            Strict date parsing
    └── gui/                      Swing desktop interface
        ├── MainWindow.java       Main window: banner, tabs, buttons
        ├── TaskFormDialog.java   New / edit task form
        ├── TaskTableModel.java   Task[] → JTable bridge
        ├── TaskCellRenderer.java Priority and status colors
        └── PriorityColors.java   Color palette
test/taskmanager/                 JUnit-free mini test framework + 7 test classes
docs/screenshot.png               Interface screenshot
```

### Architecture

```
 MainWindow (GUI) ─┐
                   ├──►  TaskManager
 ConsoleMenu ──────┘         │
       ┌─────────────┼──────────────────┐
       ▼             ▼                  ▼
  TaskHashMap   PriorityQueue     CompletedTaskList
  (id → Task)        │            (completed tasks)
                     ▼
                  MaxHeap<Task>
```

**Invariant:** every active task is in both `TaskHashMap` and `PriorityQueue`.
A completed task is removed from both and kept only in `CompletedTaskList`.
The same `Task` object is shared by reference, never copied.

### Ordering rule

`TaskComparators.BY_PRIORITY_THEN_DEADLINE`:
1. Higher priority first,
2. if equal, earlier deadline first,
3. if still equal, smaller ID (created earlier) first.

This makes the ordering **deterministic**: two tasks are never considered "equal".

---

## Data structures

### 1. Binary Max Heap — `ds/MaxHeap.java`

A complete binary tree stored in an array. Every node is greater than or equal to its children,
so the highest-priority task is always at the root (`data[0]`).

```
            Critical#2
           /          \
     Critical#6      High#4
      /     \        /    \
  High#1  Medium#5  Low#3  Low#7

example array representation: [C#2, C#6, H#4, H#1, M#5, L#3, L#7]
parent(i) = (i-1)/2    left(i) = 2i+1    right(i) = 2i+2
```

| Operation | How | Complexity |
|---|---|---|
| `insert` | Append to the end, move up while greater than parent (sift-up) | O(log n) |
| `extractMax` | Take the root, move the last element to the root, sift down | O(log n) |
| `peek` | `data[0]` | O(1) |
| `heapify` | Floyd: sift-down from the last internal node up to the root | **O(n)** |
| `removeAt(i)` | Move the last element to i, sift up if needed, otherwise sift down | O(log n) |
| `indexOf` | Linear search | O(n) |
| `heapSort` | heapify + n × extractMax | O(n log n) |

- **Advantages:** O(1) access to the maximum, O(log n) insert/remove; array-based, so there is no
  pointer overhead and it is cache-friendly. Capacity doubles when full (amortized O(1)).
- **Disadvantages:** Search is O(n) — a heap is only "partially ordered", not a sorted array or a BST.
  Producing a sorted listing requires heap sort (O(n log n)).
- **Why is heapify O(n)?** Half of the nodes are leaves (0 work), a quarter move down 1 level, ... in total
  Σ n/2^(h+1) · h = O(n). Calling `insert` n times would instead be O(n log n).

### 2. Priority Queue — `ds/PriorityQueue.java`

A Priority Queue is an **abstract data type (ADT)**: it defines the contract "give me the highest-priority item".
A Max Heap is an **implementation** of that ADT. The class delegates its work to a `MaxHeap<Task>`;
if another structure were used instead of a heap, only this class would change.

| Implementation | enqueue | dequeue | peek |
|---|---|---|---|
| Unsorted array | O(1) | O(n) | O(n) |
| Sorted array | O(n) | O(1) | O(1) |
| **Binary heap (this project)** | **O(log n)** | **O(log n)** | **O(1)** |

Since both insertion and removal are frequent in a task manager, the heap is the most balanced choice.

### 3. Hash Map — `ds/TaskHashMap.java`

Maps `int id → Task`. Collisions are resolved with **separate chaining** (a linked list in each bucket).

- Capacity is a power of two → `index = hash & (capacity - 1)` (fast bit mask instead of modulo)
- Hash function: `key * 0x9E3779B9` (Fibonacci hashing) + `h ^ (h >>> 16)`; spreads sequential IDs
- When the load factor exceeds 0.75, the capacity doubles and all nodes are redistributed (rehash)

| Operation | Average | Worst case |
|---|---|---|
| `put` | O(1) | O(n) |
| `get` / `containsKey` | O(1) | O(n) |
| `remove` | O(1) | O(n) |
| `resize` | O(n), amortized O(1) | |

- **Advantages:** Lookup by ID is O(1) on average; in a heap it would be O(n).
- **Disadvantages:** Keeps no order (listing needs a separate sort), uses extra memory,
  and a bad hash function leads to O(n) worst case. A test verifies that the longest chain is ≤ 8 for 10,000 sequential IDs.

### 4. Linked List — `ds/CompletedTaskList.java`

A singly linked list with `head` and `tail` references. Newly completed tasks are added to the front,
so the history is naturally ordered **newest to oldest**.

| Operation | Complexity |
|---|---|
| `addFirst` / `addLast` | O(1) |
| `getFirst` / `getLast` | O(1) |
| `findById` / `removeById` | O(n) |
| `toArray` (traversal) | O(n) |

- **Advantages:** O(1) insertion with no resizing or shifting like an array; ideal for a history log
  (append-only and read from the front).
- **Disadvantages:** Random access and search are O(n); extra pointer memory per node.

---

## Design decisions

1. **Remove–modify–reinsert on update.** Changing a task's priority in place inside the heap would break the
   heap property. `TaskManager.updateTask` first removes the task from the queue, changes its fields,
   then inserts it again. If only the title/description changes, the heap is not touched (O(1)).

2. **Removing from the heap is O(n).** `removeAt` is O(log n), but finding the element's index is a linear search.
   *Possible improvement:* an **indexed heap** — an extra hash map storing `id → heap index`, updated on every `swap`.
   This makes remove/update O(log n), at the cost of more code complexity and memory.
   Readability was preferred for a course project. Another alternative is **lazy deletion**
   (mark the removed item and skip it during `peek`/`extractMax`).

3. **Sorting works on a copy.** The "sort" commands apply heap sort to a copy of the queue,
   so the actual queue is not consumed. Passing a different `Comparator` lets the same heap code sort by different criteria.

4. **Layered structure.** `ConsoleMenu` and `MainWindow` only do I/O; all business rules are in `TaskManager`.
   This allows the business logic to be tested independently of the UI. Indeed, adding the Swing interface
   required no changes at all in the `model/`, `ds/` and `service/` packages.

5. **Known limitation: exposed `Task` references.** `Task` setters are public and `TaskManager`
   (`findTask`, `listTasks`, etc.) returns the real `Task` objects. The UI layers always go through
   `TaskManager.updateTask`, but calling `setPriority`/`setDeadline` directly from outside does not move the
   task in the heap, silently breaking the heap property. *Possible fix:* make the setters package-private
   or hand out read-only copies/views.

## Tests

`./build.sh test` — a mini test framework (`TestRunner`) that runs without any external library.

- **MaxHeapTest:** insert/extractMax order, empty-heap exceptions, growth, heapify,
  removeAt (sift-up and sift-down cases), heap property over 500 random operations, heap sort
- **PriorityQueueTest:** priority → deadline → ID rule, remove, sorted copy
- **TaskHashMapTest:** put/get/remove, collision chain, rehash with 10,000 elements, distribution quality
- **CompletedTaskListTest:** front/middle/end removal, `tail` consistency
- **TaskManagerTest:** end-to-end scenarios (create → update → order changes → complete → history → delete)
- **DateInputTest:** impossible dates (`31.02.2026`, `29.02.2027`, `2026-02-31`) are rejected in both formats
- **ConsoleMenuTest:** scripted menu input; updating a completed task asks no fields at all

## Sample console output

`./build.sh console-demo` → option `10` in the menu:

```
By priority + deadline — 7 tasks
ID    Priority  Deadline    Status          Title
------------------------------------------------------------------------
2     Critical  2026-12-04  1 day left      Server is down - fix ASAP
6     Critical  2026-12-06  3 days left     Study for midterm
4     High      2026-12-05  2 days left     Algorithms homework
1     High      2026-12-08  5 days left     Data Structures project report
5     Medium    2026-12-04  1 day left      Grocery shopping
7     Low       2026-12-07  4 days left     Clean the room
3     Low       2026-12-13  10 days left    Return library book
```
