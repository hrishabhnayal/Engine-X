package com.enginex.game.move;

import com.enginex.game.GameState;
import com.enginex.game.pieces.Pawn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

class EnPassantTest {
    private GameState gameState;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
    }

    @Test
    void white_pawn_can_capture_black_pawn_via_en_passant() {
        gameState.applyMove("e4");
        gameState.applyMove("a6");
        gameState.applyMove("e5");
        gameState.applyMove("d5"); // Black double push

        assertThat(gameState.getEnPassantTargetSquare()).isEqualTo("d6");

        List<Move> legalMoves = gameState.getLegalMoves();
        assertThat(legalMoves)
                .anyMatch(m -> m.getMoveType() == MoveType.EN_PASSANT && m.getToRow() == 5 && m.getToCol() == 3);
    }

    @Test
    void en_passant_capture_white_captures_black() {
        gameState.applyMove("e4");
        gameState.applyMove("a6");
        gameState.applyMove("e5");
        gameState.applyMove("d5"); // Black double push
        gameState.applyMove("exd6"); // White captures en passant

        // Pawn should be at d6, e5 should be empty, d5 should be empty
        assertThat(gameState.getBoardState().getPieceAt("d6")).isInstanceOf(Pawn.class);
        assertThat(gameState.getBoardState().getPieceAt("e5")).isNull();
        assertThat(gameState.getBoardState().getPieceAt("d5")).isNull();
    }

    @Test
    void en_passant_capture_black_captures_white() {
        gameState.applyMove("a3");
        gameState.applyMove("d5");
        gameState.applyMove("h3");
        gameState.applyMove("d4");
        gameState.applyMove("e4"); // White double push

        assertThat(gameState.getEnPassantTargetSquare()).isEqualTo("e3");
        gameState.applyMove("dxe3"); // Black captures en passant

        // Pawn should be at e3, d4 should be empty, e4 should be empty
        assertThat(gameState.getBoardState().getPieceAt("e3")).isInstanceOf(Pawn.class);
        assertThat(gameState.getBoardState().getPieceAt("d4")).isNull();
        assertThat(gameState.getBoardState().getPieceAt("e4")).isNull();
    }

    @Test
    void en_passant_target_square_cleared_on_non_pawn_move() {
        gameState.applyMove("e4");
        gameState.applyMove("a6");
        gameState.applyMove("e5");
        gameState.applyMove("d5"); // Black double push sets en passant target

        assertThat(gameState.getEnPassantTargetSquare()).isEqualTo("d6");

        gameState.applyMove("Nf3"); // White makes a non-pawn move

        assertThat(gameState.getEnPassantTargetSquare()).isNull();
    }

    @Test
    void en_passant_target_square_cleared_on_non_en_passant_pawn_move() {
        gameState.applyMove("e4");
        gameState.applyMove("a6");
        gameState.applyMove("e5");
        gameState.applyMove("d5"); // Black double push sets en passant target

        assertThat(gameState.getEnPassantTargetSquare()).isEqualTo("d6");

        gameState.applyMove("h3"); // White makes a different pawn move

        assertThat(gameState.getEnPassantTargetSquare()).isNull();
    }

    @Test
    void en_passant_invalid_if_not_on_correct_rank() {
        gameState.applyMove("e4");
        gameState.applyMove("d5"); // Black single push to d5 (relative to black it's 2 squares, but not double
                                   // push from start)
        // Wait, d5 is a double push for black pawn on d7.
        // Let's do a sequence where black pawn is on d5, but it wasn't a double push
        // just now.
        gameState.applyMove("e5");
        gameState.applyMove("d4");
        // Now black pawn is on d4. White pawn is on e5. They are not adjacent.
        // If white pushes f4, black pawn on d4 can capture en passant on f3.
        gameState.applyMove("f4");
        assertThat(gameState.getEnPassantTargetSquare()).isEqualTo("f3");

        List<Move> legalMoves = gameState.getLegalMoves();
        // The black pawn is on d4, the target is f3. They are not adjacent, so no en
        // passant.
        assertThat(legalMoves).noneMatch(m -> m.getMoveType() == MoveType.EN_PASSANT);
    }
}
