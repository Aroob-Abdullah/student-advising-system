# Student Advising System

A console application in Java that schedules advising meetings and workshops, and makes sure that nobody is booked twice.

All data lives in a self-balancing search tree (AVL) and a linked list written from scratch, without the collections of `java.util`.

## Contents

- [Features](#features)
- [Run](#run)
- [Example](#example)
- [Rules](#rules)
- [How it works](#how-it-works)
- [Design](#design)
- [Complexity](#complexity)
- [Data files](#data-files)
- [Tests](#tests)
- [Limitations](#limitations)

## Features

- Add, search for and delete students
- Schedule meetings between an advisor and a student
- Schedule workshops with several advisors and students, in a room or online
- Add or remove students and advisors from a workshop
- Cancel any event
- Show a student's schedule in chronological order
- Load all data from CSV files

## Run

You need Java 8 or later. Run these from the project folder:

```
javac -encoding UTF-8 -d bin src/advising/*.java test/AdvisingSystemTest.java
java -cp bin advising.Main
```

## Example

Scheduling a workshop (option 6):

```
Title: Exam Preparation
Location ID: 3
Advisor IDs separated by spaces: 2
Student IDs separated by spaces: 1001 1002 1004
Start (MM/DD/YYYY HH:MM): 04/05/2027 10:00
End (MM/DD/YYYY HH:MM): 04/05/2027 11:30
Workshop scheduled with ID 5.
```

Trying to book the same advisor during that workshop (option 5):

```
Advisor ID: 2
Student ID: 1002
Start (MM/DD/YYYY HH:MM): 04/05/2027 11:00
End (MM/DD/YYYY HH:MM): 04/05/2027 11:30
Not scheduled: conflict advisor.
```

Showing a student's schedule (option 4):

```
Student ID: 1001
3 | Research Skills | 03/10/2027 10:00 - 03/10/2027 12:00 | Room A | 1 advisor(s), 3 student(s)
1 | Meeting | 03/11/2027 09:00 - 03/11/2027 09:30 | Office 12 | Dr. Reem Al-Fahad with Lina Al-Omari
5 | Exam Preparation | 04/05/2027 10:00 - 04/05/2027 11:30 | Room A | 1 advisor(s), 3 student(s)
```

## Rules

- A student, an advisor or a room can't be in two events that overlap. An event may start exactly when another one ends
- A meeting takes place in the advisor's office
- A workshop can't exceed the capacity of its room. Online workshops have no limit
- An event is saved only if every rule is met, so a failed request changes nothing
- Deleting a student cancels their meetings and removes them from their workshops
- A workshop with no participants left is cancelled

## How it works

### Finding conflicts

`TimeSlot.compareTo` returns 0 when two time slots overlap:

| Case | Result |
|---|---|
| This slot ends before the other starts | -1 |
| This slot starts after the other ends | 1 |
| The two slots overlap | 0 |

Every schedule is a tree sorted by time slot. Searching the tree for a new slot therefore finds an overlapping event directly, without checking every event in the schedule.

### Keeping the tree balanced

Event IDs grow in order: 1, 2, 3 and so on. In a plain binary search tree each new ID would go to the right of the last one, and the tree would turn into one long branch.

`AVLMap` stores the height of every node. After each insertion or removal it compares the two sides of the nodes on the path, and rotates a node when the difference is more than 1:

```
1                    2
 \                  / \
  2       ->       1   3
   \
    3
```

| 1000 keys inserted in order | Longest search |
|---|---|
| Plain binary search tree | 1000 comparisons |
| `AVLMap` | 10 comparisons |

## Design

```mermaid
classDiagram
    Map <|.. AVLMap
    Person <|-- Student
    Person <|-- Advisor
    Event <|-- Meeting
    Event <|-- Workshop
    Person *-- Schedule
    Location *-- Schedule
    Schedule o-- TimeSlot
    Event --> TimeSlot
    Event --> Location
    Advisor --> Location : office
    AdvisingSystem o-- Person
    AdvisingSystem o-- Event
    AdvisingSystem o-- Location
```

| Class | Responsibility |
|---|---|
| `Map`, `AVLMap` | Sorted map interface and its AVL tree |
| `List`, `LinkedList` | Ordered results of a search or traversal |
| `DateTime`, `TimeSlot` | Validated times and overlap detection |
| `Schedule` | Events of a person or a room, by time and by ID |
| `Person`, `Student`, `Advisor` | People, each with a schedule |
| `Event`, `Meeting`, `Workshop` | Events |
| `Location` | Office, room or online |
| `AdvisingSystem` | Scheduling and deletion rules |
| `SchedulingException` | The reason why an event was refused |
| `CsvLoader`, `Main` | Loading files and the menu |

The rest of the program depends on the `Map` interface, so the tree can be replaced without changing the other classes.

## Complexity

Worst case, where `n` = students, `a` = advisors, `m` = events and `k` = events of one student.

| Operation | Time |
|---|---|
| Find a student, an advisor or an event by ID | O(log n), O(log a), O(log m) |
| Check a schedule of `k` events for a conflict | O(log k) |
| Schedule or cancel a meeting | O(log n + log a + log m) |
| Search students by name, email or major | O(n) |
| List all events | O(m) |
| Show a student's schedule | O(k log m) |

## Data files

The files in `data` hold made-up sample data and are loaded in this order:

| File | Columns |
|---|---|
| `locations.csv` | id, name, type (`office`, `room` or `online`), capacity |
| `advisors.csv` | id, name, email, office_id |
| `students.csv` | id, name, email, major |
| `meetings.csv` | advisor_id, student_id, start, end |
| `workshops.csv` | title, location_id, advisor_ids, student_ids, start, end |

IDs inside one field are separated by spaces, such as `1001 1003`. Events in the files follow the same rules as events added from the menu. A row that breaks a rule is reported and skipped.

## Tests

```
java -cp bin AdvisingSystemTest
```

The tests need no library. They cover:

- insertion, removal and order in the tree
- overlapping and back-to-back events
- room capacity and online workshops
- adding and removing advisors
- clearing every schedule when an event is cancelled or a student is deleted

## Limitations

- Changes made while the program runs are not saved to the CSV files
- Fields in the CSV files can't contain commas
