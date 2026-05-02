package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class KnightMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }



    @Test
    void knight_all_eight_moves_from_center() {
        // Place knight at center (row=4, col=4)
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = knight;
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 4, 4);
        
        // All 8 L-shaped moves should be possible from center
        assertThat(moves).hasSize(8);
    }

    @Test
    void knight_moves_correctly_from_center() {
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = knight;
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 4, 4);
        
        // Verify all 8 possible knight moves
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 6);
        assertThat(moves).anyMatch(m -> m.getToRow() == 6 && m.getToCol() == 5);
        assertThat(moves).anyMatch(m -> m.getToRow() == 6 && m.getToCol() == 3);
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 2);
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 2);
        assertThat(moves).anyMatch(m -> m.getToRow() == 2 && m.getToCol() == 3);
        assertThat(moves).anyMatch(m -> m.getToRow() == 2 && m.getToCol() == 5);
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 6);
    }

    @Test
    void knight_moves_bounded_by_board_from_corner() {
        // Place knight at corner (row=0, col=0)
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][0] = knight;
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner, only 2 moves are possible
        assertThat(moves).hasSize(2);
        assertThat(moves).anyMatch(m -> m.getToRow() == 1 && m.getToCol() == 2);
        assertThat(moves).anyMatch(m -> m.getToRow() == 2 && m.getToCol() == 1);
    }

    @Test
    void knight_moves_bounded_by_board_from_edge() {
        // Place knight at edge (row=0, col=4)
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][4] = knight;
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 0, 4);
        
        // From edge, only 4 moves are possible
        assertThat(moves).hasSize(4);
        assertThat(moves).allMatch(m -> m.getToRow() >= 0 && m.getToRow() < 8 && m.getToCol() >= 0 && m.getToCol() < 8);
    }

    @Test
    void knight_jumps_over_pieces() {
        // Place knight at center (row=4, col=4)
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = knight;
        
        // Fill all adjacent squares with pieces
        for (int r = 3; r <= 5; r++) {
            for (int c = 3; c <= 5; c++) {
                if (r != 4 || c != 4) {
                    board.getSquares()[r][c] = new Pawn(Color.BLACK);
                }
            }
        }
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 4, 4);
        
        // Knight should still have all 8 moves (jumps over pieces)
        assertThat(moves).hasSize(8);
    }

    @Test
    void knight_cannot_capture_own_color() {
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = knight;
        
        // Place white pawn at one of knight's destination squares
        board.getSquares()[5][6] = new Pawn(Color.WHITE);
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 4, 4);
        
        // Knight should have 7 moves, cannot capture own piece at (5,6)
        assertThat(moves).hasSize(7);
    }

    @Test
    void knight_from_starting_position() {
        // White knight at a1 (row=0, col=1)
        Piece knight = board.getPieceAt(0, 1);
        assertThat(knight).isInstanceOf(Knight.class);
        
        List<Move> moves = knight.generatePseudoLegalMoves(board, 0, 1);
        
        // From starting position with pawns blocking, only 2 moves
        assertThat(moves).hasSize(2);
    }

    @Test
    void all_knight_moves_within_bounds() {
        Piece knight = new Knight(Color.WHITE);
        board.clearBoard();
        
        // Test knight from every position
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                board.getSquares()[row][col] = knight;
                List<Move> moves = knight.generatePseudoLegalMoves(board, row, col);
                
                assertThat(moves)
                    .allMatch(m -> m.getToRow() >= 0 && m.getToRow() < 8 && m.getToCol() >= 0 && m.getToCol() < 8);
                
                board.getSquares()[row][col] = null;
            }
        }
    }
}
