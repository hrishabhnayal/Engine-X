package com.enginex.search;

import com.enginex.api.HttpPositionEvaluator;
import com.enginex.api.PositionEvaluator;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.move.Move;

import java.util.List;
import java.util.Objects;

public class SearchEngine {
    private static final int MATE_SCORE = 100_000; // very large number
    private static final int NEGATIVE_INFINITY = Integer.MIN_VALUE + 1;

    private final PositionEvaluator positionEvaluator;

    public SearchEngine() {
        this(new HttpPositionEvaluator());
    }

    public SearchEngine(PositionEvaluator positionEvaluator) {
        this.positionEvaluator = Objects.requireNonNull(positionEvaluator, "positionEvaluator");
    }

    public int evaluatePosition(GameState gameState, int depth) {
        Objects.requireNonNull(gameState, "gameState");
        int normalizedDepth = Math.max(depth, 0);
        int colorFactor = colorFactorEval(gameState.getCurrentTurn());
        return colorFactor * negamax(gameState, normalizedDepth, colorFactor, 0, NEGATIVE_INFINITY, Integer.MAX_VALUE);
    }

    private int negamax(GameState gameState, int depth, int colorFactor, int ply, int alpha, int beta) {
        Integer terminalScore = evaluateIfGameOver(gameState, ply);
        if (terminalScore != null) {
            return colorFactor * terminalScore;
        }

        if (depth == 0) {
            return colorFactor * positionEvaluator.evaluate(gameState);
        }

        List<Move> legalMoves = gameState.getLegalMoves();
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("game state has no legal moves and game is not over either");
        }

        int bestScore = NEGATIVE_INFINITY;
        for (Move move : legalMoves) {
            GameState childState = gameState.copy();
            childState.applyMove(move);
            int score = -negamax(childState, depth - 1, -colorFactor, ply + 1, -beta, -alpha);
            if (score > bestScore) {
                bestScore = score;
            }
            if (score > alpha) {
                alpha = score;
            }
            if (alpha >= beta) {
                return bestScore;
            }
        }
        return bestScore;
    }

    private Integer evaluateIfGameOver(GameState gameState, int ply) {
        if (gameState.isGameOver()) {
            return switch (gameState.getTerminationReason()) {
                case CHECKMATE -> scoreCheckmateAgainstSideToMove(gameState.getCurrentTurn(), ply);
                case STALEMATE, FIFTY_MOVE_RULE, THREEFOLD_REPETITION, INSUFFICIENT_MATERIAL, USER_TERMINATED -> 0;
                case NONE -> null;
            };
        }

        return null;
    }

    private int scoreCheckmateAgainstSideToMove(Color sideToMove, int ply) {
        // add or subtract ply to prioritize fastest mate
        return sideToMove == Color.WHITE ? -MATE_SCORE + ply : MATE_SCORE - ply;
    }

    private int colorFactorEval(Color color) {
        return color == Color.WHITE ? 1 : -1;
    }
}
