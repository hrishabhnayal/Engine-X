package com.enginex.game;

import com.enginex.error.InvalidMoveException;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvalidMoveExceptionTest {

    private GameState gameState;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
    }

    @Test
    void applyMove_san_throws_InvalidMoveException_for_impossible_destination() {
        // e5 is not reachable from the initial position in one move (pawns can only
        // push one or two squares)
        assertThatThrownBy(() -> gameState.applyMove("e5"))
                .isInstanceOf(InvalidMoveException.class)
                .hasMessageContaining("No legal move found for:  to e5");
    }

    @Test
    void applyMove_throws_InvalidMoveException_for_wrong_side_piece() {
        // Trying to move a black pawn (e7-e5) on White's turn is illegal
        Move blackPawnMove = new Move(6, 4, 4, 4); // e7 to e5
        assertThatThrownBy(() -> gameState.applyMove(blackPawnMove))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void applyMove_move_throws_InvalidMoveException_for_null_move() {
        assertThatThrownBy(() -> gameState.applyMove((Move) null))
                .isInstanceOf(InvalidMoveException.class)
                .hasMessageContaining("null");
    }

    @Test
    void applyMove_move_throws_InvalidMoveException_for_illegal_move_object() {
        // Row 1 col 0 is a white rook in the initial position; moving it forward one
        // square is blocked by own pawn
        Move blockedRookMove = new Move(0, 0, 1, 0);
        assertThatThrownBy(() -> gameState.applyMove(blockedRookMove))
                .isInstanceOf(InvalidMoveException.class)
                .hasMessageContaining("Illegal move");
    }

    @Test
    void exception_message_contains_attempted_move_uci() {
        // a1a2 — rook blocked by own pawn
        Move move = new Move(0, 0, 1, 0);
        assertThatThrownBy(() -> gameState.applyMove(move))
                .isInstanceOf(InvalidMoveException.class)
                .hasMessageContaining("a1a2");
    }
}
