package com.enginex.game;

import com.enginex.game.parsers.UciParser;
import com.enginex.game.pieces.King;
import com.enginex.game.pieces.Rook;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameStateDrawRuleTest {
    private static final String[] BLACK_KING_WALK = {
            "h8g7", "g7f6", "f6e5", "e5d4", "d4c3", "c3b3", "b3a3", "a3b4", "b4a4", "a4b5",
            "b5a5", "a5b6", "b6a6", "a6b7", "b7a7", "a7b8", "b8c7", "c7c6", "c6c5", "c5c4",
            "c4d3", "d3e2", "e2e1", "e1f1", "f1f2", "f2e3", "e3e4", "e4d5", "d5d6", "d6d7",
            "d7c8", "c8d8", "d8e7", "e7e6", "e6f5", "f5f4", "f4f3", "f3g2", "g2g1", "g1h1",
            "h1h2", "h2g3", "g3g4", "g4g5", "g5g6", "g6f7", "f7e8", "e8f8", "f8g8", "g8f7"
    };
    private static final String[] THREEFOLD_REPETITION_CYCLE = {
            "g1f3", "g8f6", "f3g1", "f6g8",
            "g1f3", "g8f6", "f3g1", "f6g8"
    };

    @Test
    void ends_game_after_fifty_moves_without_pawn_move_or_capture() {
        GameState gameState = GameState.initial();
        Board board = gameState.getBoardState();
        board.clearBoard();

        board.setPieceAt(0, 2, new King(Color.WHITE));
        board.setPieceAt(0, 0, new Rook(Color.WHITE));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        for (int i = 0; i < BLACK_KING_WALK.length; i++) {
            String whiteMove = i % 2 == 0 ? "a1b1" : "b1a1";
            gameState.applyMove(UciParser.parseUciMove(whiteMove));

            if (i == BLACK_KING_WALK.length - 1) {
                assertThat(gameState.isGameOver()).isFalse();
            }

            gameState.applyMove(UciParser.parseUciMove(BLACK_KING_WALK[i]));
        }

        assertThat(gameState.isGameOver()).isTrue();
        assertThat(gameState.getStatusMessage()).isEqualTo("Game ended: 50-move rule");
    }

    @Test
    void ends_game_after_third_occurrence_of_same_position() {
        GameState gameState = GameState.initial();

        for (int i = 0; i < THREEFOLD_REPETITION_CYCLE.length; i++) {
            gameState.applyMove(UciParser.parseUciMove(THREEFOLD_REPETITION_CYCLE[i]));

            if (i < THREEFOLD_REPETITION_CYCLE.length - 1) {
                assertThat(gameState.isGameOver()).isFalse();
            }
        }

        assertThat(gameState.isGameOver()).isTrue();
        assertThat(gameState.getStatusMessage()).isEqualTo("Game ended: threefold repetition");
    }


}
