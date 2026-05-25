package com.enginex.game.parsers;

import com.enginex.game.GameState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FenSerializerTest {

    @Test
    void serializesInitialPositionAsStrictFen() {
        GameState gameState = GameState.initial();

        assertThat(FenSerializer.toFen(gameState))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    @Test
    void serializesEnPassantTargetAfterDoublePawnPush() {
        GameState gameState = GameState.initial();

        gameState.applyMove(UciParser.parseUciMove("e2e4"));

        assertThat(FenSerializer.toFen(gameState))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
    }

    @Test
    void serializesUpdatedCastlingRightsAfterRookMove() {
        GameState gameState = GameState.initial();

        gameState.applyMove(UciParser.parseUciMove("h2h4"));
        gameState.applyMove(UciParser.parseUciMove("a7a6"));
        gameState.applyMove(UciParser.parseUciMove("h1h3"));

        assertThat(FenSerializer.toFen(gameState))
                .isEqualTo("rnbqkbnr/1ppppppp/p7/8/7P/7R/PPPPPPP1/RNBQKBN1 b Qkq - 1 2");
    }

    @Test
    void serializesHalfmoveClockAndFullmoveNumber() {
        GameState gameState = GameState.initial();

        gameState.applyMove(UciParser.parseUciMove("g1f3"));
        gameState.applyMove(UciParser.parseUciMove("g8f6"));

        assertThat(FenSerializer.toFen(gameState))
                .endsWith(" - 2 2");
    }
}
