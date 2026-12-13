# Leave Tracking System

A console-based Java project that manages employee leave requests. It demonstrates object-oriented programming, the Java Collections Framework, date and time handling, and file management.

**Made by Pranav Arun**

## Features

- Add and remove employees
- Submit Sick, Vacation and Maternity leave requests
- Process requests first-in, first-out, with a status history for each one
- Vacation balance (20 business days by default), deducted on approval
- Business day calculation that skips weekends and listed holidays
- Timestamps stored in UTC and shown in each employee's time zone
- Date parsing with validation, and a report of approved leave for a date range
- Data saved between runs, with backups

## Project Structure

| File | Purpose |
|---|---|
| `Main.java` | Demo and entry point |
| `LeaveTrackingSystem.java` | Main system combining all collections |
| `Employee.java` | Employee details, balance, time zone and leave history |
| `LeaveRequest.java` | Base class with the inner `StatusChange` class |
| `SickLeaveRequest.java`, `VacationLeaveRequest.java`, `MaternityLeaveRequest.java` | Leave types |
| `Approvable.java` | Interface for approving and rejecting |
| `LeaveApprovalSystem.java` | Queue of pending requests |
| `FileManager.java` | Saving, loading, searching and backups |
| `LeaveCalculator.java` | Business days, holidays and expiry |
| `LeaveRequestFormatter.java` | Date and timestamp formats |
| `DateParser.java` | Reads dates from text |
| `holidays.txt` | One holiday per line (`yyyy-MM-dd`) |

## Concepts Used

- **OOP:** inheritance, polymorphism, an interface and an inner class
- **Collections:** `ArrayList`, `HashMap`, `HashSet` and `Queue` (`LinkedList`)
- **Date and time:** `LocalDate`, `ZonedDateTime`, `ZoneId`, `DateTimeFormatter`, `ChronoUnit`
- **File I/O:** character streams, byte streams and `java.nio.file`

## Getting Started

Requires JDK 11 or higher.

```bash
git clone https://github.com/PranavArunn/Leave-Tracking-System-Java.git
cd Leave-Tracking-System-Java
javac *.java
java Main
```

Run it from the project folder so that `holidays.txt` is found. The first run adds sample data; later runs load what was saved.

## Saved Data

```
leavetracker_data/
├── employees/   # employees.csv
├── requests/    # one text file per request
├── reports/
├── backups/     # timestamped copies
└── images/      # employee profile images
```

To start again with fresh sample data, delete the `leavetracker_data` folder.

## Possible Improvements

- Menu-driven console interface
- Unit tests with JUnit
- Database storage

## Author

**Pranav Arun**
