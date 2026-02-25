package com.example.a27_08_2025;

import android.util.Log;

import java.util.*;

public class PuzzleSolver2 {

    // Clase interna para representar un nodo del puzzle
    private static class Node {
        int[][] board;
        Node parent;

        Node(int[][] board, Node parent) {
            this.board = board;
            this.parent = parent;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Node)) return false;
            int[][] b = ((Node) obj).board;
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    if (board[i][j] != b[i][j]) return false;
            return true;
        }

        @Override
        public int hashCode() {
            int hash = 0;
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    hash = hash * 31 + board[i][j];
            return hash;
        }
    }

    // Movimientos posibles (arriba, abajo, izquierda, derecha)
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    // Resuelve el puzzle y devuelve la lista de tableros paso a paso
    public static List<int[][]> solvePuzzle(int[][] initialBoard) {
        int[][] goalBoard = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 0} // 0 = hueco
        };

        Node startNode = new Node(initialBoard, null);
        Node goalNode = new Node(goalBoard, null);

        Queue<Node> queue = new LinkedList<>();
        Set<Node> visited = new HashSet<>();

        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.equals(goalNode)) {
                // Reconstruir camino
                List<int[][]> path = new ArrayList<>();
                Node n = current;
                while (n != null) {
                    path.add(0, n.board); // insertar al inicio
                    n = n.parent;
                }
                Log.d("PuzzleSolver2", "Solución encontrada en " + (path.size() - 1) + " movimientos");
                return path;
            }

            int[] zeroPos = findZero(current.board);
            int zeroRow = zeroPos[0];
            int zeroCol = zeroPos[1];

            for (int[] dir : DIRECTIONS) {
                int newRow = zeroRow + dir[0];
                int newCol = zeroCol + dir[1];
                if (newRow >= 0 && newRow < 3 && newCol >= 0 && newCol < 3) {
                    int[][] newBoard = copyBoard(current.board);
                    // Intercambiar hueco con la pieza vecina
                    newBoard[zeroRow][zeroCol] = newBoard[newRow][newCol];
                    newBoard[newRow][newCol] = 0;

                    Node nextNode = new Node(newBoard, current);
                    if (!visited.contains(nextNode)) {
                        queue.add(nextNode);
                        visited.add(nextNode);
                    }
                }
            }
        }

        Log.d("PuzzleSolver2", "No se encontró solución");
        return Collections.emptyList(); // No hay solución
    }

    private static int[] findZero(int[][] board) {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == 0) return new int[]{i, j};
        return null; // nunca debería pasar
    }

    private static int[][] copyBoard(int[][] board) {
        int[][] copy = new int[3][3];
        for (int i = 0; i < 3; i++)
            System.arraycopy(board[i], 0, copy[i], 0, 3);
        return copy;
    }
}
