package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class QueenMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }



    @Test
    void queen_moves_all_eight_directions_from_center() {
        Piece queen = new Queen(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = queen;
        
        List<Move> moves = queen.generatePseudoLegalMoves(board, 4, 4);
        
        // From center, queen should have moves combining rook + bishop (14 + 13 = 27)
        assertThat(moves).isNotEmpty();
        
        // Verify queen moves in all 8 directions
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 5);  // right
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 3);  // left
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 4);  // down
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 4);  // up
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 5);  // down-right
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 3);  // down-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 3);  // up-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 5);  // up-right
    }

    @Test
    void queen_blocked_by_piece() {
        Piece queen = new Queen(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = queen; //e5
        
        // Block one direction
        board.getSquares()[5][5] = new Pawn(Color.WHITE); //f6
        
        List<Move> moves = queen.generatePseudoLegalMoves(board, 4, 4);
        
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 5) //f6
            .isEmpty(); // Can't capture own piece

        // Should not move beyond blocking piece on that diagonal
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 6 && m.getToCol() == 6) //g7
            .isEmpty();
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 7 && m.getToCol() == 7) //h8
            .isEmpty();
        
    }

    @Test
    void queen_can_capture_enemy_piece() {
        Piece queen = new Queen(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = queen;
        
        // Place enemy piece
        board.getSquares()[5][5] = new Pawn(Color.BLACK);
        
        List<Move> moves = queen.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have capture move
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 5)
            .hasSize(1);
    }

    @Test
    void queen_from_corner() {
        Piece queen = new Queen(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][0] = queen;
        
        List<Move> moves = queen.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner, queen should have 21 moves (7 horizontal + 7 vertical + 7 diagonal)
        assertThat(moves).hasSize(21);
    }

    @Test
    void queen_all_moves_are_straight_or_diagonal() {
        Piece queen = new Queen(Color.WHITE);
        // Clear board except queen
        board.clearBoard();
        board.getSquares()[4][4] = queen;
        
        List<Move> moves = queen.generatePseudoLegalMoves(board, 4, 4);
        
        // All moves must be straight or diagonal
        assertThat(moves).allMatch(m -> {
            int rowDiff = Math.abs(m.getToRow() - 4);
            int colDiff = Math.abs(m.getToCol() - 4);
            // Either horizontal (rowDiff=0), vertical (colDiff=0), or diagonal (rowDiff==colDiff)
            return (rowDiff == 0 && colDiff > 0) || 
                   (rowDiff > 0 && colDiff == 0) || 
                   (rowDiff == colDiff && rowDiff > 0);
        });
    }
}
