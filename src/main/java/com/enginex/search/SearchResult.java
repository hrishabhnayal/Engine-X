package com.enginex.search;

import com.enginex.game.move.Move;

public class SearchResult {
    private final Move bestMove;
    private final int evaluation;

    public SearchResult(Move bestMove, int evaluation) {
        this.bestMove = bestMove;
        this.evaluation = evaluation;
    }

    public Move getBestMove() {
        return bestMove;
    }

    public int getEvaluation() {
        return evaluation;
    }
}
