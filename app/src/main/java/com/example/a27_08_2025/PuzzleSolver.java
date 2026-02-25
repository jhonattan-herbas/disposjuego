package com.example.a27_08_2025;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class PuzzleSolver {

    public static class PuzzleState {
        int[][] board;
        int moves;
        int priority;
        PuzzleState parent;
        int zeroRow, zeroCol;
        String moveDirection;

        public PuzzleState(int[][] board, int moves, PuzzleState parent, String moveDirection) {
            this.board = copyBoard(board);
            this.moves = moves;
            this.parent = parent;
            this.moveDirection = moveDirection;
            this.priority = moves + calculateManhattan();
            findZeroPosition();
        }

        private int calculateManhattan() {
            int heuristic = 0;
            int size = board.length;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    int value = board[i][j];
                    if (value != 0) {
                        int targetRow = (value - 1) / size;
                        int targetCol = (value - 1) % size;
                        heuristic += Math.abs(i - targetRow) + Math.abs(j - targetCol);
                    }
                }
            }
            return heuristic;
        }

        private void findZeroPosition() {
            int size = board.length;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (board[i][j] == 0) {
                        zeroRow = i;
                        zeroCol = j;
                        return;
                    }
                }
            }
        }

        private int[][] copyBoard(int[][] original) {
            int size = original.length;
            int[][] copy = new int[size][size];
            for (int i = 0; i < size; i++) {
                System.arraycopy(original[i], 0, copy[i], 0, size);
            }
            return copy;
        }

        public boolean isGoal() {
            int size = board.length;
            int expected = 1;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (i == size - 1 && j == size - 1) {
                        if (board[i][j] != 0) return false;
                    } else {
                        if (board[i][j] != expected++) return false;
                    }
                }
            }
            return true;
        }

        public List<PuzzleState> getNeighbors() {
            List<PuzzleState> neighbors = new ArrayList<>();
            int size = board.length;

            // Movimientos posibles: arriba, abajo, izquierda, derecha
            int[][] directions = {{-1, 0, 1}, {1, 0, 2}, {0, -1, 3}, {0, 1, 4}};
            String[] directionNames = {"UP", "DOWN", "LEFT", "RIGHT"};

            for (int d = 0; d < directions.length; d++) {
                int newRow = zeroRow + directions[d][0];
                int newCol = zeroCol + directions[d][1];

                if (newRow >= 0 && newRow < size && newCol >= 0 && newCol < size) {
                    int[][] newBoard = copyBoard(board);
                    // Intercambiar el 0 con la pieza adyacente
                    newBoard[zeroRow][zeroCol] = newBoard[newRow][newCol];
                    newBoard[newRow][newCol] = 0;

                    neighbors.add(new PuzzleState(newBoard, moves + 1, this, directionNames[d]));
                }
            }

            return neighbors;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            PuzzleState other = (PuzzleState) obj;
            return Arrays.deepEquals(board, other.board);
        }

        @Override
        public int hashCode() {
            return Arrays.deepHashCode(board);
        }
    }

    public static List<int[][]> solvePuzzle(int[][] initialBoard) {
        PriorityQueue<PuzzleState> openSet = new PriorityQueue<>(
                Comparator.comparingInt(state -> state.priority)
        );
        Set<PuzzleState> closedSet = new HashSet<>();

        PuzzleState initialState = new PuzzleState(initialBoard, 0, null, "START");
        openSet.add(initialState);

        while (!openSet.isEmpty()) {
            PuzzleState current = openSet.poll();

            if (current.isGoal()) {
                // Reconstruir la solución
                List<int[][]> solution = new ArrayList<>();
                while (current != null) {
                    solution.add(0, current.board);
                    current = current.parent;
                }
                return solution;
            }

            closedSet.add(current);

            for (PuzzleState neighbor : current.getNeighbors()) {
                if (closedSet.contains(neighbor)) continue;

                if (!openSet.contains(neighbor)) {
                    openSet.add(neighbor);
                }
            }
        }

        return null; // No se encontró solución
    }
}
