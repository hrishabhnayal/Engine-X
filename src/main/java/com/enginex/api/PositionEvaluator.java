package com.enginex.api;

import com.enginex.game.GameState;

/**
 * Interface for evaluating the strength of a chess position.
 * Implementations should return a evaluation relative to white.
 */
public interface PositionEvaluator {
    /**
     * Evaluates the given chess position.
     * 
     * @param gameState The chess position to evaluate.
     * @return An integer evaluation(like centipawns advantage). Positive values
     *         favor white,
     *         negative values favor black.
     */
    int evaluate(GameState gameState);
}
