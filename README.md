# Student Advising System

A console application in Java that manages students, advising meetings and workshops. It runs on a linked list written from scratch, without the collections of `java.util`.

## Features

- Add, search for and delete students
- Search by name, ID, email, major or year level
- Schedule meetings (one student) and workshops (several students)
- Find events by title or by student, and list all events alphabetically
- Load students and events from CSV files

## Rules

- Student IDs are unique
- A student can't have two events that overlap. An event may start exactly when another one ends
- A workshop is saved only if every student in it exists and is free
- Deleting a student deletes their meetings and removes them from their workshops. A workshop with no students left is deleted too
- When several students share a name, the program asks for the ID

## Run

You need Java 8 or later. Run these from the project folder:

```
javac -encoding UTF-8 -d bin src/advising/*.java
java -cp bin advising.Main
```

The program loads `data/students.csv` and `data/events.csv`, which hold made-up sample data.

## Example

```
Enter your choice: 7
Academic Advising | 03/16/2027 11:00 | ID 5
Course Planning | 03/11/2027 09:00 | ID 2
Graduation Review | 03/12/2027 13:00 | ID 3
Interview Workshop | 03/15/2027 14:00 | ID 4
Research Skills Workshop | 03/10/2027 10:00 | ID 1
```

## Design

| Class | Responsibility |
|---|---|
| `LinkedList<T>` | Generic singly linked list with a cursor |
| `StudentList` | Students sorted by ID |
| `EventList` | Events sorted by title |
| `Event` | Abstract base class of `Meeting` and `Workshop` |
| `DateTime` | Validated date and time that can be compared |
| `AdvisingSystem` | Scheduling and deletion rules |
| `Main` | Menu and input |

Both lists stay sorted on insertion, so printing them in order takes a single pass.

## Worst-case complexity

`n` = students, `m` = events, `p` = total workshop registrations, `s` = events of one student, `k` = events involving the deleted student.

| Operation | Time |
|---|---|
| Add a student, or find one by ID, name or email | O(n) |
| List all events alphabetically | O(m) |
| Find events by title | O(m) |
| Find events by student | O(m + p) |
| Schedule a meeting | O(n + s + m) |
| Delete a student | O(n + p + m + k·m) |

## Limitations

- Changes made while the program runs are not saved to the CSV files
- Fields in the CSV files can't contain commas, except the last one
