# Student Advising System

A console application in Java that schedules advising meetings and workshops. All data lives in a self-balancing search tree (AVL) and a linked list written from scratch, without the collections of `java.util`.

## Features

- Add, search for and delete students
- Schedule meetings between an advisor and a student
- Schedule workshops with several advisors and students, in a room or online
- Add or remove students and advisors from a workshop
- Show a student's schedule in chronological order
- Load all data from CSV files

## Rules

- A student, an advisor or a room can't be in two events that overlap. An event may start exactly when another one ends
- A meeting takes place in the advisor's office
- A workshop can't exceed the capacity of its room. Online workshops have no limit
- An event is saved only if every rule is met, so a failed request changes nothing
- Deleting a student cancels their meetings and removes them from their workshops. A workshop with no participants left is cancelled

## Run

You need Java 8 or later. Run these from the project folder:

```
javac -encoding UTF-8 -d bin src/advising/*.java test/AdvisingSystemTest.java
java -cp bin advising.Main
```

To run the tests:

```
java -cp bin AdvisingSystemTest
```

The files in `data` hold made-up sample data.

## Example

```
Enter your choice: 5
Advisor ID: 1
Student ID: 1003
Start (MM/DD/YYYY HH:MM): 03/11/2027 09:15
End (MM/DD/YYYY HH:MM): 03/11/2027 10:00
Not scheduled: conflict advisor.
```

## How conflicts are found

Comparing two time slots returns 0 when they overlap. Each schedule is a tree sorted by time slot, so searching the tree for a new slot finds a conflict directly, without checking every event.

Event IDs grow in order. In a plain binary search tree that would create one long branch, so the tree rebalances itself after every insertion and removal.

## Design

| Class | Responsibility |
|---|---|
| `Map`, `AVLMap` | Sorted map interface and its AVL tree |
| `LinkedList` | Ordered results of a search or traversal |
| `TimeSlot`, `Schedule` | Overlap detection |
| `Person`, `Student`, `Advisor` | People, each with a schedule |
| `Event`, `Meeting`, `Workshop` | Events |
| `Location` | Office, room or online |
| `AdvisingSystem` | Scheduling and deletion rules |
| `CsvLoader`, `Main` | Loading files and the menu |

## Worst-case complexity

`n` = students, `a` = advisors, `m` = events, `k` = events of one student.

| Operation | Time |
|---|---|
| Find a student, an advisor or an event by ID | O(log n), O(log a), O(log m) |
| Check a schedule of `k` events for a conflict | O(log k) |
| Schedule or cancel a meeting | O(log n + log a + log m) |
| Search students by name, email or major | O(n) |
| List all events | O(m) |
| Show a student's schedule | O(k log m) |

## Limitations

- Changes made while the program runs are not saved to the CSV files
- Fields in the CSV files can't contain commas
