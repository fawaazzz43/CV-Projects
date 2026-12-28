import numpy as np
from node import node
from try1 import number_of_connected_4_computer, number_of_connected_4_human

num_of_node_expanded = 0
visited = {}


def _winner(board):
    if number_of_connected_4_computer(board) > 0:
        return 1
    if number_of_connected_4_human(board) > 0:
        return -1
    return 0


def _terminal_score(board, depth_left):
    winner = _winner(board)
    if winner == 1:
        return 1_000_000 + depth_left
    if winner == -1:
        return -1_000_000 - depth_left
    if not np.any(board == 0):
        return 0
    return None


def _board_key(board):
    return tuple(int(value) for value in board.ravel())


def _search(state, depth, maximizing, tree, level, alpha=None, beta=None):
    global num_of_node_expanded
    num_of_node_expanded += 1
    tree.setdefault(level, []).append(state)

    terminal = _terminal_score(state.board, depth)
    if terminal is not None:
        state.value = terminal
        return None, terminal

    if depth <= 0:
        key = _board_key(state.board)
        if key not in visited:
            visited[key] = state.heurestic_function()
        state.value = visited[key]
        return None, state.value

    player = 1 if maximizing else -1
    children = state.get_children(player)
    if not children:
        state.value = 0
        return None, 0

    best_child = None
    best_value = float("-inf") if maximizing else float("inf")
    for child in children:
        _, value = _search(child, depth - 1, not maximizing, tree, level + 1, alpha, beta)
        if (maximizing and value > best_value) or (not maximizing and value < best_value):
            best_value = value
            best_child = child

        if alpha is not None and beta is not None:
            if maximizing:
                alpha = max(alpha, best_value)
            else:
                beta = min(beta, best_value)
            if alpha >= beta:
                break

    state.value = best_value
    return best_child, best_value


def minmax_algorithm(board, depth):
    global num_of_node_expanded, visited
    num_of_node_expanded, visited = 0, {}
    tree = {level: [] for level in range(max(0, depth) + 1)}
    best_move, _ = _search(board, max(1, depth), True, tree, 0)
    return best_move, tree, num_of_node_expanded


def decision(state: node, k, hight=0):
    global num_of_node_expanded, visited
    num_of_node_expanded, visited = 0, {}
    depth = max(1, int(k))
    tree = {level: [] for level in range(depth + 1)}
    best_move, _ = _search(state, depth, True, tree, 0, float("-inf"), float("inf"))
    return best_move, tree, num_of_node_expanded


def calculate_probabilities(state, chosen_col):
    """Return the probability of a move landing in each valid column."""
    if isinstance(chosen_col, (int, np.integer)):
        index = int(chosen_col)
    else:
        index = state.get_index(chosen_col)

    if index < 0 or index >= state.board.shape[1] or state.board[0, index] != 0:
        return {}

    adjacent_columns = [
        adjacent for adjacent in (index - 1, index + 1)
        if 0 <= adjacent < state.board.shape[1] and state.board[0, adjacent] == 0
    ]
    if len(adjacent_columns) == 2:
        return {index: 0.6, adjacent_columns[0]: 0.2, adjacent_columns[1]: 0.2}
    if len(adjacent_columns) == 1:
        return {index: 0.6, adjacent_columns[0]: 0.4}
    return {index: 1.0}


def _drop_piece(board, column, player):
    result = board.copy()
    for row in range(result.shape[0] - 1, -1, -1):
        if result[row, column] == 0:
            result[row, column] = player
            return node(result)
    return None


def expectiminimax(state, depth, turn, col, tree, hight):
    global num_of_node_expanded
    num_of_node_expanded += 1
    tree.setdefault(hight, []).append(state)

    terminal = _terminal_score(state.board, depth)
    if terminal is not None:
        state.value = terminal
        return terminal, None
    if depth <= 0:
        state.value = state.heurestic_function()
        return state.value, None

    if turn == "MAX":
        best_value, best_child = float("-inf"), None
        for intended_col in range(state.board.shape[1]):
            if state.board[0, intended_col] != 0:
                continue
            expected_value = 0.0
            outcomes = calculate_probabilities(state, intended_col)
            if not outcomes:
                continue
            for actual_col, probability in outcomes.items():
                child = _drop_piece(state.board, actual_col, 1)
                if child is None:
                    continue
                value, _ = expectiminimax(child, depth - 1, "MIN", None, tree, hight + 1)
                expected_value += probability * value
            if expected_value > best_value:
                best_value, best_child = expected_value, _drop_piece(state.board, intended_col, 1)
        state.value = best_value if best_child is not None else state.heurestic_function()
        return state.value, best_child

    best_value, best_child = float("inf"), None
    for child in state.get_children(-1):
        value, _ = expectiminimax(child, depth - 1, "MAX", None, tree, hight + 1)
        if value < best_value:
            best_value, best_child = value, child
    state.value = best_value if best_child is not None else state.heurestic_function()
    return state.value, best_child


def expectiminimax_decision(state: node, depth, col=None):
    global num_of_node_expanded, visited
    num_of_node_expanded, visited = 0, {}
    depth = max(1, int(depth))
    tree = {level: [] for level in range(depth + 1)}
    _, best_child = expectiminimax(state, depth, "MAX", col, tree, 0)
    return best_child, tree, num_of_node_expanded
