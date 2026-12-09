import java.util.ArrayList;
import java.util.List;

public class Board {
    
    public static final int SIZE = 7;
    private char[][] cells = new char[SIZE][SIZE];
    private char turn;
    private static final int[][] DIRECTIONS = {{1,0}, {-1,0}, {0,1}, {0,-1}};

    public Board(char[][] initial, char turn) {
        for (int row = 0; row < SIZE; row++) {
            cells[row] = initial[row].clone();
        }
        this.turn = turn;
    }

    public Board copy() {
        return new Board(cells, turn);
    }

    public char getCell(int row, int col) {
        return cells[row][col];
    }

    public char getTurn() {
        return turn;
    }

    public static char opponent(char player) {
        return player == 'O' ? 'X' : 'O';
    }

    private boolean inside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public int getPieceCount(char player) {
        int count = 0;
        for (char[] row : cells) {
            for (char cell : row) {
                if (cell == player) count++;
            }
        }
        return count;
    }

    public boolean isLegal(Move move, char player) {
        if (move == null || !inside(move.fromRow, move.fromCol)
                || !inside(move.toRow, move.toCol)) return false;
        int distance = Math.abs(move.fromRow - move.toRow)
                     + Math.abs(move.fromCol - move.toCol);
        return cells[move.fromRow][move.fromCol] == player
            && cells[move.toRow][move.toCol] == '.' && distance == 1;
    }

    public List<Move> getLegalMoves(char player) {
        List<Move> moves = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (cells[row][col] != player) continue;
                for (int[] direction : DIRECTIONS) {
                    Move move = new Move(row, col, row + direction[0], col + direction[1]);
                    if (isLegal(move, player)) moves.add(move);
                }
            }
        }
        return moves;
    }

    public int applyMove(Move move) {
        if (!isLegal(move, turn)) throw new IllegalArgumentException("Illegal move.");
        cells[move.fromRow][move.fromCol] = '.';
        cells[move.toRow][move.toCol] = turn;
        int captured = capture(opponent(turn));
        turn = opponent(turn);
        return captured;
    }

    // Find connected enemy groups using DFS. A group survives if it touches an empty square.
    private boolean findGroup(int row, int col, char enemy, boolean[][] visited, List<int[]> group) {
        visited[row][col] = true;
        group.add(new int[]{row, col});
        boolean canMove = false;
        for (int[] direction : DIRECTIONS) {
            int r = row + direction[0];
            int c = col + direction[1];
            if (!inside(r, c)) continue;
            if (cells[r][c] == '.') canMove = true;
            if (cells[r][c] == enemy && !visited[r][c]) {
                if (findGroup(r, c, enemy, visited, group)) canMove = true;
            }
        }
        return canMove;
    }

    private int capture(char enemy) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        List<int[]> captured = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (cells[row][col] != enemy || visited[row][col]) continue;
                List<int[]> group = new ArrayList<>();
                if (!findGroup(row, col, enemy, visited, group)) captured.addAll(group);
            }
        }
        // Remove all captured pieces together, after checking every group.
        for (int[] position : captured) {
            cells[position[0]][position[1]] = '.';
        }
        return captured.size();
    }

    public boolean isGameOver() {
        return getPieceCount('O') == 0 || getPieceCount('X') == 0 || getLegalMoves(turn).isEmpty();
    }

    public char getWinner() {
        if (!isGameOver()) return '.';
        if (getPieceCount('O') == 0) return 'X';
        if (getPieceCount('X') == 0) return 'O';
        return opponent(turn);
    }

    public void printBoard() {
        System.out.println();
        for (int row = 0; row < SIZE; row++) {
            System.out.print((7 - row) + "  ");
            for (char cell : cells[row]) System.out.print(cell + " ");
            System.out.println();
        }
        System.out.println("   A B C D E F G\n");
    }
}

