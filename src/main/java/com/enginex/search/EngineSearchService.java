package com.enginex.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.move.Move;

public class EngineSearchService {
    private static final int MAX_DEPTH = 3;
    private final SearchEngine engine;

    public EngineSearchService() {
        this.engine = new MinimaxSearchEngine();
    }

    public SearchResult findBestMove(GameState gameState) {

        int evaluation;
        List<Move> legalMoves = gameState.getLegalMoves();
        HashMap<Move, Integer> moveScores = new HashMap<>();

        for (Move move : legalMoves) {
            GameState childState = gameState.copy();
            childState.applyMove(move);
            evaluation = engine.evaluatePosition(childState, MAX_DEPTH - 1);
            moveScores.put(move, evaluation);
        }

        return getHighestEvaluatedMove(moveScores, gameState.getCurrentTurn());
    }

    private SearchResult getHighestEvaluatedMove(HashMap<Move, Integer> moveEvaluations, Color currentTurn) {
        Move bestMove = null;
        int bestEvaluation = (currentTurn == Color.WHITE) ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Map.Entry<Move, Integer> entry : moveEvaluations.entrySet()) {
            Move move = entry.getKey();
            int evaluation = entry.getValue();
            if ((currentTurn == Color.WHITE && evaluation > bestEvaluation) ||
                    (currentTurn == Color.BLACK && evaluation < bestEvaluation)) {
                bestEvaluation = evaluation;
                bestMove = move;
            }
        }

        return new SearchResult(bestMove, bestEvaluation);
    }

}
