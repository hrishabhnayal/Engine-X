package com.enginex.game.rules;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class GameFinishedChecksTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
        board.clearBoard();
    }

    // ==========================================================================
    // isCheckmate
    // NOTE: currentTurn = the side that JUST moved.
    // isCheckmate checks whether the OPPONENT of currentTurn is mated.
    // ==========================================================================

    @Test
    void checkmate_queen_and_king_corner_trap_white_king() {
        // White King h1 (0,7), Black Queen g2 (1,6), Black King f3 (2,5).
        // Queen attacks h1 diagonally (1,6)→(0,7). King cannot escape:
        // g1 (0,6) covered by queen (col 6), h2 (1,7) covered by queen (row 1),
        // g2 (1,6) is the queen protected by black king.
        board.setPieceAt(0, 7, new King(Color.WHITE));
        board.setPieceAt(1, 6, new Queen(Color.BLACK));
        board.setPieceAt(2, 5, new King(Color.BLACK));

        // Black just delivered checkmate → currentTurn = BLACK
        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isTrue();
    }

    @Test
    void checkmate_two_rooks_ladder_white_king() {
        // White King a1 (0,0).
        // Black Rook c1 (0,2) — checks king along rank 1; protected by rook on c2.
        // Black Rook c2 (1,2) — covers entire rank 2 (blocks a2 and b2) and protects
        // c1.
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(0, 2, new Rook(Color.BLACK));
        board.setPieceAt(1, 2, new Rook(Color.BLACK));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isTrue();
    }

    @Test
    void checkmate_detected_for_black_king() {
        // Mirror: Black King h8 (7,7), White Queen g7 (6,6), White King f6 (5,5).
        board.setPieceAt(7, 7, new King(Color.BLACK));
        board.setPieceAt(6, 6, new Queen(Color.WHITE));
        board.setPieceAt(5, 5, new King(Color.WHITE));

        // White just moved → currentTurn = WHITE
        assertThat(GameFinishedChecks.isCheckmate(board, Color.WHITE)).isTrue();
    }

    @Test
    void not_checkmate_king_has_escape_square() {
        // White King e4 (3,4) checked by Black Rook e8 (7,4).
        // King has many escape squares (d3, d4, d5, f3, f4, f5).
        board.setPieceAt(3, 4, new King(Color.WHITE));
        board.setPieceAt(7, 4, new Rook(Color.BLACK));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_checkmate_king_can_capture_unprotected_attacker() {
        // White King e1 (0,4) checked by Black Rook d1 (0,3). Rook is unprotected.
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 3, new Rook(Color.BLACK));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_checkmate_friendly_piece_can_block_check() {
        // White King a1 (0,0), White Rook c3 (2,2).
        // Black Rook a8 (7,0) checks king along a-file.
        // White Rook can interpose at a3 (2,0) → not checkmate.
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(2, 2, new Rook(Color.WHITE));
        board.setPieceAt(7, 0, new Rook(Color.BLACK));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_checkmate_stalemate_is_not_checkmate() {
        // Stalemate: White King a1 (0,0), Black Queen b3 (2,1), Black King c2 (1,2).
        // King has no moves but is NOT in check → stalemate, not checkmate.
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(2, 1, new Queen(Color.BLACK));
        board.setPieceAt(1, 2, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isCheckmate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_checkmate_from_initial_position() {
        Board initial = new Board();
        // White has 20 legal moves from start — definitely not checkmate.
        assertThat(GameFinishedChecks.isCheckmate(initial, Color.BLACK)).isFalse();
        assertThat(GameFinishedChecks.isCheckmate(initial, Color.WHITE)).isFalse();
    }

    // ==========================================================================
    // isStalemate
    // ==========================================================================

    @Test
    void stalemate_queen_and_king_corner() {
        // White King a1 (0,0), Black Queen b3 (2,1), Black King c2 (1,2).
        // Queen covers b1 (col 1) and a2 (diagonal). King has no legal moves,
        // and is NOT in check.
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(2, 1, new Queen(Color.BLACK));
        board.setPieceAt(1, 2, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isStalemate(board, Color.BLACK)).isTrue();
    }

    @Test
    void stalemate_rook_and_king_corner() {
        // White King a1 (0,0), Black Rook b2 (1,1), Black King c3 (2,2).
        // Rook on (1,1): covers row 1 (→ a2 blocked) and col 1 (→ b1 blocked).
        // b2 (1,1) is the rook itself, protected by black king. No moves for white
        // king.
        // King at (0,0) is NOT directly attacked by the rook → stalemate.
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(1, 1, new Rook(Color.BLACK));
        board.setPieceAt(2, 2, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isStalemate(board, Color.BLACK)).isTrue();
    }

    @Test
    void not_stalemate_king_has_legal_moves() {
        // King in the centre has many available squares.
        board.setPieceAt(3, 3, new King(Color.WHITE));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isStalemate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_stalemate_checkmate_position_returns_false() {
        // Checkmate: White King h1 (0,7), Black Queen g2 (1,6), Black King f3 (2,5).
        // King has no moves AND is in check → isStalemate must be false.
        board.setPieceAt(0, 7, new King(Color.WHITE));
        board.setPieceAt(1, 6, new Queen(Color.BLACK));
        board.setPieceAt(2, 5, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isStalemate(board, Color.BLACK)).isFalse();
    }

    @Test
    void not_stalemate_from_initial_position() {
        Board initial = new Board();
        assertThat(GameFinishedChecks.isStalemate(initial, Color.BLACK)).isFalse();
        assertThat(GameFinishedChecks.isStalemate(initial, Color.WHITE)).isFalse();
    }

    @Test
    void stalemate_detected_for_black_king() {
        // Mirror corner trap for black: Black King h8 (7,7),
        // White Queen g6 (5,6), White King f6 (5,5).
        // Queen on (5,6) covers h6 (row 5? no — let me use a cleaner position).
        // Black King a8 (7,0), White Queen b6 (5,1), White King c6 (5,2).
        board.setPieceAt(7, 0, new King(Color.BLACK));
        board.setPieceAt(5, 1, new Queen(Color.WHITE));
        board.setPieceAt(5, 2, new King(Color.WHITE));

        // White just moved → currentTurn = WHITE, checking if BLACK is stalemated.
        assertThat(GameFinishedChecks.isStalemate(board, Color.WHITE)).isTrue();
    }

    // ==========================================================================
    // isInsufficientMaterial
    // ==========================================================================

    @Test
    void insufficient_material_king_vs_king() {
        board.setPieceAt(0, 0, new King(Color.WHITE));
        board.setPieceAt(7, 7, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void insufficient_material_king_and_bishop_vs_king() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 2, new Bishop(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void insufficient_material_king_and_knight_vs_king() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 1, new Knight(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void insufficient_material_king_vs_king_and_bishop() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));
        board.setPieceAt(7, 2, new Bishop(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void insufficient_material_king_vs_king_and_knight() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));
        board.setPieceAt(7, 6, new Knight(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void insufficient_material_kb_vs_kb_same_color_square() {
        // White bishop at (0,0): (0+0)%2 = 0 (light square)
        // Black bishop at (2,0): (2+0)%2 = 0 (light square) — same color → draw
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 0, new Bishop(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));
        board.setPieceAt(2, 0, new Bishop(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isTrue();
    }

    @Test
    void sufficient_material_kb_vs_kb_different_color_squares() {
        // White bishop at (0,0): (0+0)%2 = 0 (light)
        // Black bishop at (7,2): (7+2)%2 = 1 (dark) — different color → not a draw
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 0, new Bishop(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));
        board.setPieceAt(7, 2, new Bishop(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isFalse();
    }

    @Test
    void sufficient_material_king_and_rook_vs_king() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 0, new Rook(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isFalse();
    }

    @Test
    void sufficient_material_king_and_queen_vs_king() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(3, 3, new Queen(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isFalse();
    }

    @Test
    void sufficient_material_king_and_pawn_vs_king() {
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(4, 4, new Pawn(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isFalse();
    }

    @Test
    void sufficient_material_two_knights_vs_king() {
        // K+N+N vs K — not in the FIDE insufficient material list for our
        // implementation
        board.setPieceAt(0, 4, new King(Color.WHITE));
        board.setPieceAt(0, 1, new Knight(Color.WHITE));
        board.setPieceAt(0, 6, new Knight(Color.WHITE));
        board.setPieceAt(7, 4, new King(Color.BLACK));

        assertThat(GameFinishedChecks.isInsufficientMaterial(board)).isFalse();
    }

    @Test
    void sufficient_material_initial_board() {
        Board initial = new Board();
        assertThat(GameFinishedChecks.isInsufficientMaterial(initial)).isFalse();
    }
}
