package com.enginex.search;

import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.TerminationReason;
import com.enginex.game.parsers.UciParser;
import com.enginex.game.pieces.Knight;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class SearchEngineTest {

    @Test
    void usesPositionEvaluatorAtLeafNodes() {
        AtomicInteger evaluations = new AtomicInteger();
        SearchEngine engine = new SearchEngine(gameState -> {
            evaluations.incrementAndGet();
            return 37;
        });

        int score = engine.evaluatePosition(GameState.initial(), 0);

        assertThat(score).isEqualTo(37);
        assertThat(evaluations).hasValue(1);
    }

    @Test
    void keepsLeafScoresWhiteCentricWhenBlackIsToMove() {
        AtomicInteger evaluations = new AtomicInteger();
        SearchEngine engine = new SearchEngine(gameState -> {
            evaluations.incrementAndGet();
            return 24;
        });
        GameState gameState = GameState.initial();
        gameState.applyMove(UciParser.parseUciMove("e2e4"));

        int score = engine.evaluatePosition(gameState, 0);

        assertThat(score).isEqualTo(24);
        assertThat(evaluations).hasValue(1);
    }

    @Test
    void choosesHighestWhiteCentricScoreWhenWhiteToMove() {
        SearchEngine engine = new SearchEngine(gameState -> {
            if (hasKnightOnSquare(gameState, "f3", Color.WHITE)) {
                return 6;
            }
            if (hasKnightOnSquare(gameState, "c3", Color.WHITE)) {
                return 1;
            }
            if (hasKnightOnSquare(gameState, "h3", Color.WHITE)) {
                return -2;
            }
            return 0;
        });

        int score = engine.evaluatePosition(GameState.initial(), 1);

        assertThat(score).isEqualTo(6);
    }

    @Test
    void choosesLowestWhiteCentricScoreWhenBlackToMove() {
        SearchEngine engine = new SearchEngine(gameState -> {
            if (hasKnightOnSquare(gameState, "f6", Color.BLACK)) {
                return -4;
            }
            if (hasKnightOnSquare(gameState, "c6", Color.BLACK)) {
                return 2;
            }
            if (hasKnightOnSquare(gameState, "h6", Color.BLACK)) {
                return 7;
            }
            return 0;
        });
        GameState gameState = GameState.initial();
        gameState.applyMove(UciParser.parseUciMove("e2e4"));

        int score = engine.evaluatePosition(gameState, 1);

        assertThat(score).isEqualTo(-4);
    }

    @Test
    void scoresCheckmateWithoutCallingEvaluator() {
        AtomicInteger evaluations = new AtomicInteger();
        SearchEngine engine = new SearchEngine(gameState -> {
            evaluations.incrementAndGet();
            return 0;
        });
        GameState gameState = GameState.initial();
        gameState.applyMove(UciParser.parseUciMove("f2f3"));
        gameState.applyMove(UciParser.parseUciMove("e7e5"));
        gameState.applyMove(UciParser.parseUciMove("g2g4"));
        gameState.applyMove(UciParser.parseUciMove("d8h4"));

        int score = engine.evaluatePosition(gameState, 3);

        assertThat(gameState.isGameOver()).isTrue();
        assertThat(score).isLessThan(-90_000);
        assertThat(evaluations).hasValue(0);
    }

    @Test
    void scoresThreefoldRepetitionWithoutCallingEvaluator() {
        AtomicInteger evaluations = new AtomicInteger();
        SearchEngine engine = new SearchEngine(gameState -> {
            evaluations.incrementAndGet();
            return 99;
        });
        GameState gameState = GameState.initial();

        applyMoves(
                gameState,
                "g1f3", "g8f6", "f3g1", "f6g8",
                "g1f3", "g8f6", "f3g1", "f6g8"
        );

        int score = engine.evaluatePosition(gameState, 2);

        assertThat(gameState.isGameOver()).isTrue();
        assertThat(gameState.getTerminationReason()).isEqualTo(TerminationReason.THREEFOLD_REPETITION);
        assertThat(score).isZero();
        assertThat(evaluations).hasValue(0);
    }

    private static void applyMoves(GameState gameState, String... uciMoves) {
        for (String uciMove : uciMoves) {
            gameState.applyMove(UciParser.parseUciMove(uciMove));
        }
    }

    private static boolean hasKnightOnSquare(GameState gameState, String square, Color color) {
        return gameState.getBoardState().getPieceAt(square) instanceof Knight knight
                && knight.getColor() == color;
    }
}
