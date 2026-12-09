import java.util.Scanner;
import java.util.Arrays;

public class Main {
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        char[][] cells = new char[7][7];
        for (char[] row : cells) Arrays.fill(row, '.');

        int closed = readNumber("Number of closed positions (0-41): ", 0, 41);
        placePieces(cells, '#', closed);
        placePieces(cells, 'O', 4);
        placePieces(cells, 'X', 4);

        int mode = readNumber("1: Human vs Computer, 2: Human vs Human: ", 1, 2);
        char computer = 'X';
        char first;
        if (mode == 1) {
            computer = readSymbol("Computer symbol (O/X): ");
            int starter = readNumber("Who starts? 1: Human, 2: Computer: ", 1, 2);
            first = starter == 2 ? computer : Board.opponent(computer);
        } else {
            first = readSymbol("Starting player (O/X): ");
        }

        Board board = new Board(cells, first);
        AI ai = new AI();
        board.printBoard();

        while (!board.isGameOver()) {
            char player = board.getTurn();
            Move move;
            if (mode == 1 && player == computer) {
                long start = System.nanoTime();
                move = ai.chooseMove(board.copy());
                double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
                System.out.printf("AI time: %.3f seconds%n", seconds);
                if (seconds > 5) System.out.println("Warning: AI exceeded five seconds.");
                if (!board.isLegal(move, player)) {
                    System.out.println("AI returned no legal move. Implement AI.java first.");
                    return;
                }
                System.out.println("Computer: " + move);
            } else {
                move = readMove(board, player);
            }
            int captured = board.applyMove(move);
            System.out.println("Captured: " + captured);
            board.printBoard();
        }
        System.out.println("Winner: " + board.getWinner());
    }

    private static void placePieces(char[][] cells, char symbol, int count) {
        for (int i = 1; i <= count; i++) {
            while (true) {
                System.out.print("Position " + i + " for " + symbol + ": ");
                String position = input.nextLine().trim().toUpperCase();
                if (position.matches("[A-G][1-7]")) {
                    int row = '7' - position.charAt(1);
                    int col = position.charAt(0) - 'A';
                    if (cells[row][col] == '.') {
                        cells[row][col] = symbol;
                        break;
                    }
                }
                System.out.println("Invalid or occupied position.");
            }
        }
    }

    private static Move readMove(Board board, char player) {
        while (true) {
            System.out.print(player + " move (C4 C5): ");
            try {
                Move move = Move.parse(input.nextLine());
                if (board.isLegal(move, player)) return move;
            } catch (IllegalArgumentException e) {
                // Ask for the move again.
            }
            System.out.println("Invalid move. Try again.");
        }
    }

    private static int readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int number = Integer.parseInt(input.nextLine().trim());
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException e) {
                // Ask for a number again.
            }
            System.out.println("Invalid number.");
        }
    }

    private static char readSymbol(String prompt) {
        while (true) {
            System.out.print(prompt);
            String symbol = input.nextLine().trim().toUpperCase();
            if (symbol.equals("O") || symbol.equals("X")) return symbol.charAt(0);
        }
    }
}

