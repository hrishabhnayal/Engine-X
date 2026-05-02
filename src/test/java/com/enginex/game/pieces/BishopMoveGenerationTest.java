package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class BishopMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void bishop_moves_diagonally_all_directions_from_center() {
        // Place bishop at center (row=4, col=4)
        Piece bishop = new Bishop(Color.WHITE);
        board.getSquares()[4][4] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // From center, bishop should have moves in all 4 diagonal directions
        assertThat(moves).isNotEmpty();
        
        // Verify moves in all 4 directions
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 5); // down-right
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 3); // down-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 3); // up-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 5); // up-right
    }

    @Test
    void bishop_blocked_by_piece() {
        Piece bishop = new Bishop(Color.WHITE);
        board.getSquares()[4][4] = bishop;
        
        // Block one diagonal
        board.getSquares()[5][5] = new Pawn(Color.WHITE);
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // Should not be able to move beyond the blocking piece
        assertThat(moves)
            .filteredOn(m -> m.getToRow() > 5 && m.getToCol() > 5)
            .isEmpty();
    }

    @Test
    void bishop_can_capture_enemy_piece() {
        Piece bishop = new Bishop(Color.WHITE);
        board.getSquares()[4][4] = bishop;
        
        // Place enemy piece on diagonal
        board.getSquares()[5][5] = new Pawn(Color.BLACK);
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have move to capture enemy piece
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 5)
            .hasSize(1);
    }

    @Test
    void bishop_cannot_move_horizontally() {
        Piece bishop = new Bishop(Color.WHITE);
        board.getSquares()[4][4] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // Should not have any horizontal moves (same row)
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 4)
            .isEmpty();
    }

    @Test
    void bishop_cannot_move_vertically() {
        Piece bishop = new Bishop(Color.WHITE);
        board.getSquares()[4][4] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // Should not have any vertical moves (same col)
        assertThat(moves)
            .filteredOn(m -> m.getToCol() == 4)
            .isEmpty();
    }

    @Test
    void bishop_from_corner() {
        Piece bishop = new Bishop(Color.WHITE);
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        board.getSquares()[0][0] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner, should have 7 moves (one diagonal direction with 7 squares)
        assertThat(moves).hasSize(7);
    }

    @Test
    void bishop_from_edge_with_clear_path() {
        Piece bishop = new Bishop(Color.WHITE);
        // Clear board except bishop
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        board.getSquares()[0][0] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner with clear path, should have 7 moves on the long diagonal
        assertThat(moves).hasSize(7);
    }

    @Test
    void bishop_all_moves_are_diagonal() {
        Piece bishop = new Bishop(Color.WHITE);
        // Clear board except bishop
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        board.getSquares()[4][4] = bishop;
        
        List<Move> moves = bishop.generatePseudoLegalMoves(board, 4, 4);
        
        // All moves must be diagonal (abs(rowDiff) == abs(colDiff))
        assertThat(moves).allMatch(m -> {
            int rowDiff = Math.abs(m.getToRow() - 4);
            int colDiff = Math.abs(m.getToCol() - 4);
            return rowDiff == colDiff;
        });
    }
}
