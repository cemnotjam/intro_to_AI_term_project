import java.util.ArrayList;
import java.util.List;

public class Board {

    public static final int SIZE = 7;

    private char[][] cells = new char[SIZE][SIZE];
    private char turn;

    private int maxMoves;
    private int moveCount;

    private static final int[][] DIRECTIONS = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    public Board(char[][] initial, char turn, int maxMoves) {

        for (int row = 0; row < SIZE; row++) {
            cells[row] = initial[row].clone();
        }

        this.turn = turn;
        this.maxMoves = maxMoves;
        this.moveCount = 0;
    }

    public Board copy() {

        Board child = new Board(cells, turn, maxMoves);
        child.moveCount = moveCount;

        return child;
    }

    public char getCell(int row, int col) {
        return cells[row][col];
    }

    public char getTurn() {
        return turn;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public static char opponent(char player) {
        return player == 'O' ? 'X' : 'O';
    }

    private boolean inside(int row, int col) {

        return row >= 0 && row < SIZE
            && col >= 0 && col < SIZE;
    }

    public int getPieceCount(char player) {

        int count = 0;

        for (char[] row : cells) {
            for (char cell : row) {
                if (cell == player) {
                    count++;
                }
            }
        }

        return count;
    }

    public boolean isLegal(Move move, char player) {

        if (move == null
                || !inside(move.fromRow, move.fromCol)
                || !inside(move.toRow, move.toCol)) {
            return false;
        }

        int distance = Math.abs(move.fromRow - move.toRow)
                     + Math.abs(move.fromCol - move.toCol);

        return cells[move.fromRow][move.fromCol] == player
            && cells[move.toRow][move.toCol] == '.'
            && distance == 1;
    }

    public List<Move> getLegalMoves(char player) {

        List<Move> moves = new ArrayList<>();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                if (cells[row][col] != player) {
                    continue;
                }

                for (int[] direction : DIRECTIONS) {

                    Move move = new Move(
                        row, col,
                        row + direction[0],
                        col + direction[1]
                    );

                    if (isLegal(move, player)) {
                        moves.add(move);
                    }
                }
            }
        }

        return moves;
    }

    public int applyMove(Move move) {

        if (isGameOver() || !isLegal(move, turn)) {
            throw new IllegalArgumentException("Illegal move.");
        }

        cells[move.fromRow][move.fromCol] = '.';
        cells[move.toRow][move.toCol] = turn;

        int captured = capture();

        moveCount++;
        turn = opponent(turn);

        return captured;
    }

    // Checks whether a piece has any empty adjacent square.
    private boolean isBlocked(int row, int col) {

        for (int[] direction : DIRECTIONS) {

            int r = row + direction[0];
            int c = col + direction[1];

            if (inside(r, c) && cells[r][c] == '.') {
                return false;
            }
        }

        return true;
    }

    // Captures blocked pieces from both players.
    private int capture() {

        List<int[]> captured = new ArrayList<>();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                char piece = cells[row][col];

                if (piece == 'O' || piece == 'X') {

                    if (isBlocked(row, col)) {
                        captured.add(new int[]{row, col});
                    }
                }
            }
        }

        // Remove all captured pieces simultaneously.
        for (int[] position : captured) {
            cells[position[0]][position[1]] = '.';
        }

        return captured.size();
    }

    public boolean isGameOver() {

        return getPieceCount('O') == 0
            || getPieceCount('X') == 0
            || moveCount >= maxMoves
            || getLegalMoves(turn).isEmpty();
    }

    public char getWinner() {

        if (!isGameOver()) {
            return '.';
        }

        int oCount = getPieceCount('O');
        int xCount = getPieceCount('X');

        if (oCount == 0 && xCount == 0) {
            return '.';
        }

        if (oCount == 0) {
            return 'X';
        }

        if (xCount == 0) {
            return 'O';
        }

        if (moveCount >= maxMoves) {

            if (oCount > xCount) {
                return 'O';
            }

            if (xCount > oCount) {
                return 'X';
            }

            return '.';
        }

        return opponent(turn);
    }

    public void printBoard() {

        System.out.println();

        for (int row = 0; row < SIZE; row++) {

            System.out.print((7 - row) + "  ");

            for (char cell : cells[row]) {
                System.out.print(cell + " ");
            }

            System.out.println();
        }

        System.out.println("   A B C D E F G");

        System.out.println(
            "Moves: " + moveCount + "/" + maxMoves
        );

        System.out.println();
    }
}