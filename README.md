# Battleship — Java Edition

A Java implementation of the classic Battleship strategy game, developed as a computer science project. Play against a computer opponent through a Swing graphical interface or a terminal-based interface.

## Features

- Graphical interface built with Java Swing
- Text-based gameplay with manual or automatic ship placement
- Computer-controlled opponent and hit/miss tracking
- Fleet and game-board management
- Player statistics and game save/load options

## Getting started

Install a Java Development Kit (JDK 8 or newer). No external libraries are required. A desktop environment is required for the graphical mode.

```bash
git clone https://github.com/Cjwanne/battleship-java.git
cd battleship-java
javac -d out *.java
java -cp out MainApp
```

Choose option 1 for the graphical interface, option 2 for manual ship placement in the terminal, option 3 for automatic placement, or option 4 to exit.

## Project structure

| Class | Responsibility |
| --- | --- |
| `MainApp` | Application entry point and mode selection |
| `BattleshipGUI` | Swing interface |
| `BattleshipGame` | Text-based gameplay and game logic |
| `GameBoard` | Board representation |
| `Fleet` | Fleet management and placement |
| `Ship` | Individual ship representation |
| `PlayerStats` | Player statistics |
| `GameIO` | Save and load operations |
| `Display` | Text output and board presentation |
| `InputHelper` | Input handling |

## Skills demonstrated

Java programming, object-oriented design, encapsulation, event-driven interfaces, input validation, file I/O and game-state management.

## Build verification

All ten source classes compile successfully. Full interactive gameplay has not been independently tested for this repository preparation.

## Author

Joanna Uzonwanne — Computer Science student.
