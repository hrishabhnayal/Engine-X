package com.enginex.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.move.Move;

public class EngineSearchService {
    // TODO: implement position caching
    private static final int MAX_DEPTH = 3;
    private final SearchEngine engine;

    public EngineSearchService() {
        this(new SearchEngine());
    }

    public EngineSearchService(SearchEngine engine) {
        this.engine = engine;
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

        switch (currentTurn) {
            case WHITE:
                for (Map.Entry<Move, Integer> entry : moveEvaluations.entrySet()) {
                    if (entry.getValue() > bestEvaluation) {
                        bestEvaluation = entry.getValue();
                        bestMove = entry.getKey();
                    }
                }
                break;
            case BLACK:
                for (Map.Entry<Move, Integer> entry : moveEvaluations.entrySet()) {
                    if (entry.getValue() < bestEvaluation) {
                        bestEvaluation = entry.getValue();
                        bestMove = entry.getKey();
                    }
                }
                break;
        }

        return new SearchResult(bestMove, bestEvaluation);
    }

}
