# Connect 4 — AI Opponent (Minimax, Alpha-Beta, Expectiminimax)

A playable Connect 4 game in Python where the opponent is an AI written from scratch: three search
algorithms, a hand-built evaluation function, and a bitboard representation of the board.

Lab 2 of the Artificial Intelligence course, Faculty of Engineering, Alexandria University.

## Why this is not a toy implementation

Most Connect 4 implementations scan the board with nested loops on every move. This one packs the
whole 7×6 board into two Python integers — one bit per cell, one integer per player — so the two
operations that dominate the search cost become bit arithmetic:

- **Win detection**: four connected cells is a shift-and-mask chain,
  `x & (x<<1) & (x<<2) & (x<<3)`, masked per direction (rows, columns, both diagonals).
- **Threat counting**: the evaluation counts open 3-in-a-rows and *double threats* — positions
  where one player threatens two wins at once — using precomputed masks. In Connect 4 this is what
  actually separates a strong player from a weak one.

## What is implemented

| Part | Where |
|---|---|
| Bitboard packing, win and threat masks | `heurestic_function.py` |
| Evaluation: connected-4, connected-3, double threats, centre control | `heurestic_function.py`, `try1.py` |
| Minimax, alpha-beta pruning, expectiminimax | `Algorithms.py` |
| Search node and tree bookkeeping | `node.py`, `tree.py` |
| Tkinter interfaces | `GUI.py`, `Connect4GUI.py` |

Three selectable AI modes:

1. **Minimax** — full search to depth *K*, no pruning.
2. **Alpha-beta** — same decision, far fewer nodes expanded; the cut-off lives in `minimizeAB` /
   `maximizeAB`.
3. **Expectiminimax** — treats the opponent's replies as probabilistic rather than adversarial.

Positions are memoised by their packed integer, so a board reached through two different move orders
is evaluated once.

## How to run

```bash
pip install -r requirements.txt
python GUI.py
```

Python 3.9+ with `tkinter` (included in the standard Windows installer). Pick the search depth and
the AI mode in the side panel, then play.

`GUI.py` is the main interface and includes the optional search-tree view. `Connect4GUI.py` is a
second, simpler interface over the same engine — run whichever you prefer.

Every move prints its timing and the number of nodes the engine expanded to the console. That makes
the effect of pruning visible in one experiment: set depth 5 and compare minimax against alpha-beta.

## What I would do next

- Split the engine from the GUI so it can be benchmarked headless.
- Add unit tests for the bitboard win detection against a naive loop implementation.
- Put a nodes-expanded / time table per depth in this README, since the numbers are the point.
