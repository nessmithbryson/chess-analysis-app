# Chess Analysis App

## Project Overview

A Java chess application that allows users to play chess, make legal moves, and analyze board positions using the Stockfish chess engine.

The goal of this project was to build an interactive chess application that combines a playable chessboard with real-time chess engine analysis.

## Features

- Interactive chessboard built with Java Swing
- Legal chess move validation
- Alternating turns between White and Black
- Check, checkmate, and draw detection
- Pawn promotion
- Move history
- Undo previous moves
- Position analysis using Stockfish
- Best-move recommendations
- Best-move highlighting on the chessboard
- Position evaluation displayed with an evaluation bar

## Technologies Used

- Java
- Java Swing
- Maven
- ChessGame Java library
- Stockfish chess engine
- Git and GitHub

## How It Works

The application uses Java Swing to display the chessboard and handle user interaction. The ChessGame library manages chess rules, board positions, and legal moves.

When a position is analyzed, the application sends the board position to Stockfish using the Universal Chess Interface (UCI) protocol. Stockfish evaluates the position and returns a recommended move and evaluation.

The application then displays the evaluation, highlights the recommended move, and updates the evaluation bar.

## System Architecture

```mermaid
flowchart TD
    A[User] --> B[Java Swing Interface]
    B --> C[ChessBoard]

    C --> D[ChessGame Library]
    D --> C

    C --> E[StockfishEngine]
    E -->|UCI Commands| F[Stockfish Engine]
    F -->|Evaluation and Best Move| E
    E --> C

    C --> B
```

The Java Swing interface handles user interaction and displays the chessboard. The ChessBoard class coordinates the game, using the ChessGame library for legal moves and StockfishEngine for position analysis.

## Example Analysis

1. The user makes a move on the chessboard.
2. The application updates the board position.
3. The current position is sent to Stockfish.
4. Stockfish returns an evaluation and its recommended move.
5. The application displays the evaluation and highlights the best move.

**Example output:**

- Evaluation: `+1.25`
- Best move: `Nf3`

*Example values are illustrative and will vary depending on the position.*

## Running the Application

1. Clone or download the project repository.
2. Open the project in IntelliJ IDEA.
3. Make sure JDK 25 is configured.
4. Allow Maven to load the project's dependencies.
5. Make sure the Stockfish executable is located in the project's `engine` directory.
6. Build and run the application's main Java class.

## Project Roadmap

- [x] Set up the Java project and GitHub repository.
- [x] Create a chessboard with pieces in their starting positions.
- [x] Implement legal chess moves.
- [x] Connect Stockfish to the Java application.
- [x] Display Stockfish evaluations and recommended moves.
- [x] Add an evaluation bar.
- [x] Highlight Stockfish's recommended move.
- [x] Implement move history and undo functionality.

## Project Demo

Video walkthrough: *[Click Here For Video Walkthrough](https://youtu.be/HgNFgl4sfXM)*