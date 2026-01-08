# Enterprise Scheduling & Analytics System

A professional-grade, MVC-architected scheduling application designed to manage complex event hierarchies across multiple timezones. This system features a hot-swappable interface (CLI/GUI), advanced recurrence rules, and an extensible analytics engine for time-management insights.

---

## 📖 Table of Contents
- [Key Features](#-key-features)
- [Architecture & Design](#-architecture--design)
- [Analytics Engine](#-analytics-engine)
- [Installation & Usage](#-installation--usage)
- [CLI Command Guide](#-cli-command-guide)
- [Project Structure](#-project-structure)
- [Quality Assurance](#-quality-assurance)

---

## 🚀 Key Features

### Multi-Calendar & Timezone Support
Seamlessly manages multiple calendars (e.g., **Work**, **Home**) with distinct IANA timezones. All time calculations are timezone-aware using Java’s `ZonedDateTime`.

### Complex Recurrence Rules
Create event series that:
- Repeat on specific weekdays
- End after **N** occurrences
- Stop on a specific date

### Bulk Event Management
Advanced commands to copy events between calendars by:
- Specific date
- Date ranges  
  Includes automatic conflict detection.

### Dual Interface
- **GUI**: Event-driven Swing interface using the **Observer pattern** and dynamic dashboards
- **CLI**: Robust command-line interface supporting:
    - Interactive mode
    - Headless/scripted mode

### Data Portability
- **iCal Support**: Export to standard `.ics` format with strict UTC conversion (Google Calendar, Outlook)
- **CSV Export**: Spreadsheet-ready reports

---

## 🏗 Architecture & Design

This project strictly adheres to **SOLID principles** to ensure maintainability and scalability.

### The MVC Pattern

The application is decoupled into three layers:

- **Model**  
  Pure Java business logic (POJOs), completely unaware of the View or Controller.

- **View**  
  Defines how data is presented.  
  Implementations:
    - `TextualView` (`System.out`)
    - `CalendarGuiView` (Swing)

- **Controller**  
  Orchestrates data flow.  
  `CalendarRunner` acts as the entry point, injecting dependencies to toggle between GUI and CLI controllers.

### Design Patterns Implemented

```mermaid
classDiagram
    class CalendarRunner {
        +main()
    }
    class CalendarApplication {
        <<interface>>
        +createCalendar()
    }
    class CalendarController {
        <<interface>>
        +run()
    }
    class MetricCalculator {
        <<interface>>
        +visit(Event)
    }
    class IcsExporter {
        +exportToIcs()
    }

    CalendarRunner ..> CalendarApplication : injects
    CalendarRunner ..> CalendarController : creates
    CalendarController --> CalendarApplication : manipulates
    CalendarApplication "1" *-- "*" Calendar
    Calendar "1" *-- "*" Event
    MetricCalculator ..> Event : analyzes
    IcsExporter ..> Calendar : exports
```
*   **Command Pattern:** User actions in the CLI are encapsulated as objects (e.g., `CreateEventCommand`, `CopyEventsOnDayCommand`), allowing for modular command parsing and easy extension.

*   **Strategy Pattern:** The **Analytics** module uses `MetricCalculator` interfaces (e.g., `BusiestDayCalculator`). New metrics can be added without modifying the core `Event` class (Open/Closed Principle).

*   **Builder Pattern:** Used in `Event.java` to construct immutable Event objects, handling optional fields cleanly.

*   **Factory/Facade:** `CalendarApplicationImpl` acts as a facade, managing the lifecycle of multiple `Calendar` instances.
    
---

## 📊 Analytics Engine

The system includes a powerful analytics engine located in `calendar.model.analytics`. It calculates insights over any given date range using the Visitor pattern approach.

**Supported Metrics:**

*   **Workload Analysis:** Total events, Average events/day.

*   **Trend Analysis:** Busiest day, Least busy day.

*   **Categorization:** Events by Subject, Weekday, or Month.

*   **Modality:** Online vs. Physical meeting ratios.

---

## 💻 Installation & Usage

### Prerequisites

*   Java Development Kit (JDK) 11 or higher.


### Building the Project

Compile the source code from the root directory:

Bash

    javac -d bin -sourcepath src/main/java src/main/java/CalendarRunner.java

### Running the Application

**1\. Graphical User Interface (GUI)** Run without arguments to launch the Swing interface:

Bash

    java -cp bin CalendarRunner

**2\. Interactive CLI Mode** Run with the `--mode interactive` flag to type commands manually:

Bash

    java -cp bin CalendarRunner --mode interactive

**3\. Headless (Scripted) Mode** Run with the `--mode headless` flag and a file path to execute a batch script:

Bash

    java -cp bin CalendarRunner --mode headless commands.txt
---
## ⌨️ CLI Command Guide

The CLI supports a natural language syntax. Below are examples of valid commands:

**Calendar Management**



    create calendar --name "Work" --timezone "America/New_York"
    use calendar --name "Work"

**Scheduling**



    // Recurring Series (Mon/Wed/Fri for 10 occurrences)
    create event "Standup" from 2025-10-20T09:00 to 2025-10-20T09:15 repeats M,W,F for 10 times

**Bulk Operations & Export**


    // Copy all events from one day to another in a different calendar
    copy events on 2025-10-20 --target "Home" to 2025-10-21
    
    // Export to iCal
    export cal "my_schedule.ics"

---
## 📂 Project Structure



    src/main/java/calendar
    ├── controller
    │   ├── commands                // Command Pattern Implementation
    │   ├── CalendarController.java // CLI Controller
    │   └── CalendarGuiController.java // GUI Controller
    ├── model
    │   ├── Event.java              // Immutable Event interface
    │   ├── Calendar.java           // Business logic interface
    │   └── analytics               // Strategy Pattern metrics
    ├── view
    │   ├── TextualView.java
    │   └── CalendarGuiViewImpl.java // Swing Implementation
    └── util
        ├── CalendarExporter.java   // CSV Logic
        └── IcsExporter.java        // iCal Logic
---
## 🛡 Quality Assurance

*   **Unit Testing:** Comprehensive JUnit 5 test suite.

*   **Mutation Testing:** Achieved **100% mutation coverage** via Pitest, ensuring the test suite is robust against code changes and logic errors.

*   **Code Quality:** Strictly typed, no raw types, and no "magic numbers."


* * *

_Created by \[JATAN PATEL] - 2025_






