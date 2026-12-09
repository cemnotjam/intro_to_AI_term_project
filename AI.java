import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AI {

    public Move chooseMove(Board board) {

        char player = board.getTurn();
        List<Move> moves = board.getLegalMoves(player);
    
        //List<Board> successors = getSuccessors(board);
    
        //System.out.println("Legal moves: " + moves.size());
    
        //System.out.println("Successors: " + successors.size());
    
        if (moves.isEmpty()) {
            return null;
        }
    
        Random random = new Random();
    
        return moves.get(random.nextInt(moves.size()));
    }

    public List<Board> getSuccessors(Board board) {

        List<Board> successors = new ArrayList<>();
    
        char player = board.getTurn();
        List<Move> moves = board.getLegalMoves(player);
        
        
        for (Move move : moves) {

            Board child = board.copy();
            child.applyMove(move);
            successors.add(child);
        }
    
        return successors;
    }

    public int evaluate(Board board, char player) {

        char opponent = Board.opponent(player);
        int playerCount = board.getPieceCount(player);
        int opponentCount = board.getPieceCount(opponent);

        int evaluationScore = playerCount - opponentCount;

        return evaluationScore;

    }
}
