import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AI {

    public Move chooseMove(Board board, char player) {

        List<Move> moves = board.getLegalMoves(player);

        List<Board> successors = getSuccessors(board, player);

        System.out.println("Legal moves: " + moves.size());

        System.out.println("Successors: " + successors.size());

        if (moves.isEmpty()) {
            return null;
        }

        Random random = new Random();

        return moves.get(random.nextInt(moves.size()));
    }

    public List<Board> getSuccessors(Board board, char player) {

        List<Board> successors = new ArrayList<>();

        List<Move> moves = board.getLegalMoves(player);

        for (Move move : moves) {

            Board child = board.copy();

            child.applyMove(move);

            successors.add(child);
        }

        return successors;
    }
}
git 
