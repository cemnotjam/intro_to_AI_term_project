import java.util.ArrayList;
import java.util.List;

public class AI {

    public Move chooseMove(Board board) {

        char player = board.getTurn();
        List<Move> moves = board.getLegalMoves(player);
    
        if (moves.isEmpty()) {
            return null;
        }

        return moves.get(greedySearch(board, player));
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

        //How many pieces does the player have vs how many pieces does the opponent have
        //The evaluation score is the difference between the two counts

        char opponent = Board.opponent(player);
        int playerCount = board.getPieceCount(player);
        int opponentCount = board.getPieceCount(opponent);

        int evaluationScore = playerCount - opponentCount;

        if(board.isGameOver()) {
            char winner = board.getWinner();

            if (winner == player) {
                return 1000;
            } else if (winner == opponent) {
                return -1000;
            }
        }
        
        return evaluationScore;

    }
    public int greedySearch(Board board, char player) {

        // Calculates and returns the index of the best successor board

        List<Board> successors = getSuccessors(board);

        int bestScore = Integer.MIN_VALUE;
        int bestIndex = -1;

        for (int i = 0; i < successors.size(); i++) {

            int score = evaluate(successors.get(i), player);

            if (score > bestScore) {
                bestScore = score;
                bestIndex = i;
            }
        }

        return bestIndex;
    } 

    public int minimax(Board board, int depth, char player) {
        
        if (depth == 0 || board.isGameOver()) {
            return evaluate(board, player);
        }
        
        // we will use recursion

        List<Board> successors = getSuccessors(board);

        if (board.getTurn() == player) {

            int maxEval = Integer.MIN_VALUE;

            for (Board child : successors) {
                int eval = minimax(child, depth - 1, player);
                maxEval = Math.max(maxEval, eval);
            }
            return maxEval;

        } else {

            int minEval = Integer.MAX_VALUE;

            for (Board child : successors) {
                int eval = minimax(child, depth - 1, player);
                minEval = Math.min(minEval, eval);
            }
            return minEval;
        }

    }

    //implementing minimax search
    public int minimaxSearch(Board board, char player, int depth) {

        List<Board> successors = getSuccessors(board);

        int bestScore = Integer.MIN_VALUE;
        int bestIndex = -1;

        for (int i = 0; i < successors.size(); i++) {

            int score = minimax(successors.get(i), depth - 1, player);

            if (score > bestScore || bestIndex == -1) {
                bestScore = score;
                bestIndex = i;
            }
        }

        return bestIndex;
    }

    public int alphaBeta(Board board, int depth, char player,int alpha, int beta) {
        
        if (depth == 0 || board.isGameOver()) {
            return evaluate(board, player);
        }

        List<Board> successors = getSuccessors(board);

        if (board.getTurn() == player) {

            int maxEval = Integer.MIN_VALUE;

            for (Board child : successors) {
                int eval = alphaBeta(child, depth - 1, player, alpha, beta);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break; // beta puring
                }
            }
            return maxEval;

        } else {

            int minEval = Integer.MAX_VALUE;

            for (Board child : successors) {

                int eval = alphaBeta(child, depth - 1, player, alpha, beta);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                if (beta <= alpha) {
                    break; // alpha puring
                }
            }
            return minEval;
        }

    }
    public int alphaBetaSearch(Board board, char player, int depth) {

        List<Board> successors = getSuccessors(board);

        int bestScore = Integer.MIN_VALUE;
        int bestIndex = -1;

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (int i = 0; i < successors.size(); i++) {

            int score = alphaBeta(successors.get(i), depth - 1,
                                player, alpha, beta);

            if (score > bestScore || bestIndex == -1) {
                bestScore = score;
                bestIndex = i;
            }

            alpha = Math.max(alpha, bestScore);
        }

        return bestIndex;
    }
}
