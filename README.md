# Student Advising System

Schedules advising meetings and workshops without booking anyone twice. Conflicts are found in O(log n), even in the worst case, using an AVL tree built from scratch in Java.

```
Advisor ID: 2
Student ID: 1002
Start (MM/DD/YYYY HH:MM): 04/05/2027 11:00
End (MM/DD/YYYY HH:MM): 04/05/2027 11:30
Not scheduled: conflict advisor.
```

## Highlights

- **Fast conflict detection.** A schedule with `k` events is checked in O(log k), not by comparing every event
- **100 times fewer comparisons.** After inserting 1000 IDs in order, the longest search takes 10 comparisons instead of the 1000 of a plain binary search tree
- **All or nothing.** Every rule is checked before anything is saved, so a refused workshop leaves no trace
- **Built from scratch.** The map, the tree and the linked list use no collections from `java.util`
- **Tested.** The tree, conflicts, capacity and cancellation are covered by tests that need no library

## What it does

- Books meetings in the advisor's office, and workshops in a room or online
- Respects room capacity and the schedules of students, advisors and rooms
- Deletes a student together with their meetings and workshop places
- Searches students by name, email or major
- Loads its data from CSV files

## How conflicts are found

Two time slots are compared like this:

| Case | `compareTo` returns |
|---|---|
| This slot ends before the other starts | -1 |
| This slot starts after the other ends | 1 |
| They overlap | 0 |

Each schedule is a tree sorted by time slot. In a search tree, 0 means "found", so looking up a new slot finds any event that overlaps with it.

## Complexity

Worst case for `n` stored items, compared with the simpler structures that could hold them:

| Operation | Linked list | Binary search tree | AVL tree (used here) |
|---|---|---|---|
| Find by ID | O(n) | O(n) | **O(log n)** |
| Detect a conflict in a schedule | O(n) | O(n) | **O(log n)** |
| Insert a new ID | O(n) | O(n) | **O(log n)** |
| Remove by ID | O(n) | O(n) | **O(log n)** |
| List everything in order | O(n) | O(n) | O(n) |

A plain binary search tree is fast on average, but event IDs grow in order (1, 2, 3...), which is its worst case. The AVL tree rebalances after every change, so its height stays O(log n).

Searching students by name, email or major is still O(n), because the tree is sorted by ID.

## Design

```mermaid
classDiagram
    Map <|.. AVLMap
    Schedule *-- Map
    Person *-- Schedule
    Location *-- Schedule
    Person <|-- Student
    Person <|-- Advisor
    Event <|-- Meeting
    Event <|-- Workshop
    AdvisingSystem o-- Person
    AdvisingSystem o-- Event
    AdvisingSystem o-- Location
```

The program uses the tree only through the `Map` interface, so another implementation can replace it without touching the scheduling rules.

## Run

Requires Java 8 or later.

```
javac -d bin src/advising/*.java test/*.java
java -cp bin advising.Main
```

To run the tests: `java -cp bin AdvisingSystemTest`

## Limitations

Changes made in the menu are kept only while the program runs. They are not written back to the CSV files.
