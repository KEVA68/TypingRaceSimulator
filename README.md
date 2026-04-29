# TypingRaceSimulator

Object Oriented Programming Project — ECS414U

Author: Kartik Jain
Version: 1.0

This project is 2-part Java application that simulates a typing race. Multiple typists race to complete a passage of text, advancing character by character — or sliding backwards when they mistype.

 It includes a text-based simulation (Part I) and a GUI simulation (Part II).

## Project Structure

```
TypingRaceSimulator/
├── .git/    # Git repository folder (hidden)
├── Part1/    # Textual simulation (Java, command-line)
│   ├── Typist.java      # Core typist entity
│   └── TypingRace.java      # Race simulation engine, Application entry point
├── Part2/    # GUI simulation (Java Swing)
│   ├── short.txt     # Contains 4 short passages
│   ├── medium.txt     # Contains 4 medium passages
│   ├── DifficultyModifiers.java     # ADT for optional difficulty modifiers to be applied to race
│   ├── long.txt     # Contains 4 long passages
│   ├── Typist.java      # Typist entity with same logic as Part1 version
│   └── TypingRaceFrame.java      # Race simulation that extends JFrame
├── TypingRaceSimulator_Spec.pdf      # The project specification & tasks
└── README.md      # This file
```

## Setup Instructions

- To compile and execute the project, you must have Java Development Kit (JDK) installed and configured in your system path.
- If you don't have a JDK installed, you can install the latest version from Oracle's website.

## Part 1 — Textual Simulation

### How to compile

```bash
javac Part1/*.java
```

### How to run

The race is started by calling `startRace()` on a `TypingRace` object.
A simple way to test this is to run the TypingRace.java file. The main method in this file currently contains the below code:

```java
public static void main(String[] args) {
    TypingRace race = new TypingRace(40);
    race.addTypist(new Typist('①', "TURBOFINGERS", 0.85), 1);
    race.addTypist(new Typist('②', "QWERTY_QUEEN",  0.60), 2);
    race.addTypist(new Typist('③', "HUNT_N_PECK",   0.30), 3);
    race.startRace();
}
```

Then run:

```bash
java Part1/TypingRace
```

## Part 2 — GUI Simulation

### How to compile

```bash
cd Part2
javac *.java
```

### How to run

The graphical version of the race is started by calling `startRaceGUI()` on a `TypingRaceFrame` object.
A simple way to test this is to run the TypingRaceFrame.java file:

```bash
java TypingRaceFrame
```


## Dependencies

- Java Development Kit (JDK) 11 or higher (tested with standard ```javac``` / ```java```)
- No 3rd party libraries required
- Part 2 uses Java Swing, which is part of standard JDK

## Notes

- All code should compile and run using standard command-line tools without any IDE-specific configuration.
- The starter code in Part1 was originally written by Ty Posaurus. It contained known issues — finding and fixing them was part of the coursework.
- A main() method was added in TypingRace.java for testing purposes.

## Git Usage

- As per the coursework specification, I implemented Git version control from the beginning of the project.
- The local Git repo is linked to the remote repo on GitHub. Link to GitHub repo: https://github.com/KEVA68/TypingRaceSimulator/tree/main
- Commits made regularly with descriptive messages.
- All development of Text-based race simulation was done on the main branch.
- All development of GUI-based race simulation was done on the gui-development branch and later merged into main branch.

