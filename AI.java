import java.util.ArrayList;
import java.util.List;

public class AI {

    public Move chooseMove(Board board) {

        char player = board.getTurn();
        List<Move> moves = board.getLegalMoves(player);
    
        if (moves.isEmpty()) {
            return null;
        }

        return moves.get(alphaBetaSearch(board, player, 3));    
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

        int mobilityScore = mobility(board, player);
        int centralityScore = centrality(board, player);
        int safetyScore = safety(board, player);

        // Combine the scores with weights
        return 3 * mobilityScore + 2 * centralityScore + 1 * safetyScore;

    }

    public int mobility(Board board, char player) {

        // Calculate the number of legal moves for player
        int playerMobility = board.getLegalMoves(player).size();

        // Calculate the number of legal moves for opponent
        char opponent = Board.opponent(player);
        int opponentMobility = board.getLegalMoves(opponent).size();

        // Return the difference
        return playerMobility - opponentMobility;
    }

    public int centrality(Board board, char player) {

        // Calculate the centrality score for player
        int playerCentrality = 0;

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                if (board.getCell(row, col) == player) {
                    playerCentrality += (3 - Math.abs(3 - row)) + (3 - Math.abs(3 - col));
                }
            }
        }

        // Calculate the centrality score for opponent
        char opponent = Board.opponent(player);
        int opponentCentrality = 0;

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                if (board.getCell(row, col) == opponent) {
                    opponentCentrality += (3 - Math.abs(3 - row)) + (3 - Math.abs(3 - col));
                }
            }
        }

        // Return the difference
        return playerCentrality - opponentCentrality;
    }

    public int safety(Board board, char player) {

        // Calculate the safety score for player
        int playerSafety = 0;

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                if (board.getCell(row, col) == player) {
                    // Check if the piece is on the edge of the board
                    if (row == 0 || row == 6 || col == 0 || col == 6) {
                        playerSafety += 1;
                    }
                }
            }
        }

        // Calculate the safety score for opponent
        char opponent = Board.opponent(player);
        int opponentSafety = 0;

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                if (board.getCell(row, col) == opponent) {
                    // Check if the piece is on the edge of the board
                    if (row == 0 || row == 6 || col == 0 || col == 6) {
                        opponentSafety += 1;
                    }
                }
            }
        }

        // Return the difference
        return playerSafety - opponentSafety;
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
