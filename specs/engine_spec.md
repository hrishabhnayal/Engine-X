# ENGINE-X — Specification (v0.1)

Prototype chess engine using tree search with ML-based position evaluation.

---

## Overview

ENGINE-X combines:
1. A machine learning model that performs **one-shot evaluation** of a chess position.
2. A tree search algorithm that uses this evaluation to select the best move.

### Evaluation Model
- The ML model takes a board position as input and outputs a scalar evaluation score: (only example can change)
  - Positive → advantage for White
  - Negative → advantage for Black

### Search Strategy
- The engine performs a depth-limited tree search (minimax-style):
  - If child nodes are expanded:
    - White: maximize evaluation
    - Black: minimize evaluation
  - If a node is not expanded (leaf):
    - Use one-shot ML evaluation
- The engine selects the move with the optimal evaluation.

---

## Functional Requirements (FR)

**FR-1: Game Initialization**
- The engine shall start from the standard initial chess position.
- Arbitrary position input (e.g., FEN) is out of scope for v0.1.

**FR-2: Input/Output Format**
- The engine shall:
  - Accept moves in **SAN (Standard Algebraic Notation)**.
  - Output the selected move in SAN.
- Internal communication may use UCI-compatible formats.

**FR-3: Move Validation**
- The engine shall:
  - Validate all input moves
  - Reject illegal moves with descriptive error messages

**FR-4: Move Generation**
- The engine shall generate all legal moves, including:
  - castling
  - en passant
  - promotions
  - etc.

**FR-5: Move Selection**
- The engine shall output:
  - exactly one move (best move)

- Optional (deferred beyond v0.1):
  - evaluation score
  - search depth
  - principal variation

**FR-6: Search Control**
- The engine shall support at least one configurable constraint:
  - maximum search depth (required for v0.1)
- Optional future controls:
  - maximum time per move
  - maximum nodes explored

**FR-7: Model Integration**
- The engine shall obtain position evaluations via an external ML model.
- The system shall support updating the model without recompiling the Java engine.

---

## Non-Functional Requirements (NFR)

**NFR-1: Technology Stack**
- Core engine (game logic, move generation, search) shall be implemented in Java.
- Model training shall be implemented in Python.

**NFR-2: Python–Java Integration**
- The ML model shall be served as a local inference service (e.g., HTTP API).
- The Java engine shall query this service for position evaluations.
- The API contract must be stable and versioned.

**NFR-3: Performance**
- The engine shall return a move within the configured search constraint.
- For depth-limited search:
  - Execution time should scale predictably with depth.

**NFR-4: Determinism**
- Given identical:
  - move history
  - model version
  - search depth  
  the engine shall produce consistent outputs.

**NFR-5: Error Handling**
- The system shall handle:
  - invalid moves
  - inference service failures  
- Failures must not crash the engine; meaningful errors must be returned.

**NFR-6: Modularity**
- The system shall maintain separation of concerns like:
  - board representation
  - move generation
  - search logic
  - evaluation (ML interface)
  - I/O handling <br>
   (need not be this exact format ,this is just an example)

---

## Out of Scope (v0.1)
- Graphical UI
- Arbitrary position input (FEN)
- Opening books
- Endgame tablebases
- Multiplayer/network play

---