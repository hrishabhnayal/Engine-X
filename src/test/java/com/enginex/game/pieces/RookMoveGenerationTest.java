package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class RookMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }



    @Test
    void rook_moves_horizontally_and_vertically_from_center() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // From center with clear path, rook should have 14 moves (7 horizontal + 7 vertical)
        assertThat(moves).hasSize(14);
    }

    @Test
    void rook_moves_horizontally() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have horizontal moves
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 5);
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 3);
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 0);
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 7);
    }

    @Test
    void rook_moves_vertically() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have vertical moves
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 4);
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 4);
        assertThat(moves).anyMatch(m -> m.getToRow() == 0 && m.getToCol() == 4);
        assertThat(moves).anyMatch(m -> m.getToRow() == 7 && m.getToCol() == 4);
    }

    @Test
    void rook_blocked_by_piece() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        // Block vertical path
        board.getSquares()[6][4] = new Pawn(Color.WHITE);
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // Should not move beyond the blocking piece vertically
        assertThat(moves)
            .filteredOn(m -> m.getToCol() == 4 && m.getToRow() > 6)
            .isEmpty();
    }

    @Test
    void rook_can_capture_enemy_piece() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        // Place enemy piece on horizontal line
        board.getSquares()[4][6] = new Pawn(Color.BLACK);
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have move to capture
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 4 && m.getToCol() == 6)
            .hasSize(1);
    }

    @Test
    void rook_cannot_move_diagonally() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // Should not have diagonal moves
        assertThat(moves).noneMatch(m -> {
            int rowDiff = Math.abs(m.getToRow() - 4);
            int colDiff = Math.abs(m.getToCol() - 4);
            return rowDiff > 0 && colDiff > 0;
        });
    }

    @Test
    void rook_from_corner() {
        Piece rook = new Rook(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][0] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner, rook should have 14 moves (7 right + 7 down)
        assertThat(moves).hasSize(14);
    }

    @Test
    void all_rook_moves_are_horizontal_or_vertical() {
        Piece rook = new Rook(Color.WHITE);
        // Clear board except rook
        board.clearBoard();
        board.getSquares()[4][4] = rook;
        
        List<Move> moves = rook.generatePseudoLegalMoves(board, 4, 4);
        
        // All moves must be horizontal or vertical
        assertThat(moves).allMatch(m -> {
            int rowDiff = Math.abs(m.getToRow() - 4);
            int colDiff = Math.abs(m.getToCol() - 4);
            return (rowDiff == 0 && colDiff > 0) || (rowDiff > 0 && colDiff == 0);
        });
    }
}
