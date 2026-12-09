import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AI {

    public Move chooseMove(Board board) {

        List<Move> moves = board.getLegalMoves(board.getTurn());
    
        //List<Board> successors = getSuccessors(board);
    
        Random random = new Random();
    
        return moves.get(random.nextInt(moves.size()));
    }

}
