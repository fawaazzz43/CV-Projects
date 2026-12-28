# Connect 4 AI

A desktop Connect 4 game built with Python and Tkinter. You can choose the search depth, your disc color, and whether to display the search tree. The AI can play using Minimax or Alpha-Beta pruning.

## Requirements

- Python 3.10 or newer
- NumPy
- Tkinter (usually included with the standard Python installation; on Ubuntu, install `python3-tk` if it is missing)

## Setup

Open a terminal in this folder and install the dependency:

```bash
python -m pip install -r requirements.txt
```

## Run

```bash
python GUI.py
```

The game opens in a separate window. Choose the depth and color, then select the AI search method and start playing.

## Files

- `GUI.py` contains the game windows and board interaction.
- `Algorithms.py` contains Minimax and Alpha-Beta search.
- `node.py` represents a board state and generates possible moves.
- `heurestic_function.py` and `try1.py` contain board evaluation helpers.
- `tree.py` displays the search tree when that option is enabled.
