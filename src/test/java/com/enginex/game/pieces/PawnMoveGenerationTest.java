package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PawnMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void whitePawn_singleMoveForward_fromStartingPosition() {
        // White pawn at a2 (row=1, col=0)
        List<Move> moves = board.getPieceAt(1, 0).generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 2 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void whitePawn_doublePushFromStart() {
        // White pawn at a2 (row=1, col=0)
        List<Move> moves = board.getPieceAt(1, 0).generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 3 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void whitePawn_doubleMove_onlyFromStartRow() {
        // Move pawn from a2 to a4 manually and verify it can't double push again
        Piece pawn = board.getPieceAt(1, 0);
        board.getSquares()[3][0] = pawn;
        board.getSquares()[1][0] = null;
        
        // Now from a4 (row=3), pawn should only move to a5 (row=4)
        List<Move> moves = pawn.generatePseudoLegalMoves(board, 3, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 0)
            .isEmpty();
    }

    @Test
    void whitePawn_blocked_by_piece_ahead() {
        // Place a piece in front of white pawn at a2
        Piece pawn = board.getPieceAt(1, 0);
        board.getSquares()[2][0] = new Knight(Color.WHITE);
        
        List<Move> moves = pawn.generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves).isEmpty();
    }

    @Test
    void whitePawn_diagonalCapture() {
        // Place black pawn in front of white pawn diagonally
        Piece whitePawn = board.getPieceAt(1, 0); // a2
        Piece blackPawn = board.getPieceAt(6, 1); // b7
        
        // Move white pawn to a4 (row=3, col=0)
        board.getSquares()[3][0] = whitePawn;
        board.getSquares()[1][0] = null;
        
        // Move black pawn to b5 (row=4, col=1)
        board.getSquares()[4][1] = blackPawn;
        board.getSquares()[6][1] = null;
        
        List<Move> moves = whitePawn.generatePseudoLegalMoves(board, 3, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 4 && m.getToCol() == 1)
            .hasSize(1);
    }

    @Test
    void whitePawn_cannot_capture_friendly_piece() {
        // Place white piece diagonally ahead
        Piece whitePawn = board.getPieceAt(1, 0);
        board.getSquares()[2][1] = new Knight(Color.WHITE);
        
        List<Move> moves = whitePawn.generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 2 && m.getToCol() == 1)
            .isEmpty();
    }

    @Test
    void whitePawn_cannot_move_backward() {
        Piece pawn = board.getPieceAt(1, 0);
        
        // Generate moves and verify no moves go to row 0
        List<Move> moves = pawn.generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 0)
            .isEmpty();
    }

    @Test
    void blackPawn_singleMoveForward_fromStartingPosition() {
        // Black pawn at a7 (row=6, col=0)
        List<Move> moves = board.getPieceAt(6, 0).generatePseudoLegalMoves(board, 6, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void blackPawn_doublePushFromStart() {
        // Black pawn at a7 (row=6, col=0)
        List<Move> moves = board.getPieceAt(6, 0).generatePseudoLegalMoves(board, 6, 0);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 4 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void blackPawn_diagonalCapture() {
        // Place white pawn diagonally ahead of black pawn
        Piece blackPawn = board.getPieceAt(6, 1);
        Piece whitePawn = board.getPieceAt(1, 0);
        
        // Move black pawn to b5 (col=1, row=4)
        board.getSquares()[4][1] = blackPawn;
        board.getSquares()[6][1] = null;
        
        // Move white pawn to a4 (col=0, row=3)
        board.getSquares()[3][0] = whitePawn;
        board.getSquares()[1][0] = null;
        
        List<Move> moves = blackPawn.generatePseudoLegalMoves(board, 4, 1);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 3 && m.getToCol() == 0)
            .hasSize(1);
        // assert that move type is capture if we had that implemented
        // assertThat(moves.get(0).getMoveType()).isEqualTo(MoveType.CAPTURE);
    }

    @Test
    void pawn_move_bounded_by_board() {
        // Test pawn at edge columns can't move off board
        Piece pawn = board.getPieceAt(1, 0); // a-file
        
        List<Move> moves = pawn.generatePseudoLegalMoves(board, 1, 0);
        
        assertThat(moves).allMatch(m -> m.getToCol() >= 0 && m.getToCol() < 8);
    }
}
