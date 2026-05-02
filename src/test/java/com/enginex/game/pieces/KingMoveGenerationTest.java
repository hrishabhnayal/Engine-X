package com.enginex.game.pieces;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class KingMoveGenerationTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }



    @Test
    void king_moves_one_square_all_directions_from_center() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = king;
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 4, 4);
        
        // From center, king should have 8 moves
        assertThat(moves).hasSize(8);
    }

    @Test
    void king_moves_one_square_only() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = king;
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 4, 4);
        
        // Verify all moves are exactly one square away
        assertThat(moves).allMatch(m -> {
            int rowDiff = Math.abs(m.getToRow() - 4);
            int colDiff = Math.abs(m.getToCol() - 4);
            return rowDiff == 1 || colDiff == 1;
        });
    }

    @Test
    void king_moves_in_all_eight_directions() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = king;
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 4, 4);
        
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 5); // right
        assertThat(moves).anyMatch(m -> m.getToRow() == 4 && m.getToCol() == 3); // left
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 4); // down
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 4); // up
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 5); // down-right
        assertThat(moves).anyMatch(m -> m.getToRow() == 5 && m.getToCol() == 3); // down-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 3); // up-left
        assertThat(moves).anyMatch(m -> m.getToRow() == 3 && m.getToCol() == 5); // up-right
    }

    @Test
    void king_from_corner() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][0] = king;
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 0, 0);
        
        // From corner, king should have 3 moves
        assertThat(moves).hasSize(3);
    }

    @Test
    void king_from_edge() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[0][4] = king;
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 0, 4);
        
        // From edge, king should have 5 moves
        assertThat(moves).hasSize(5);
    }

    @Test
    void king_can_capture_enemy_piece() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = king;
        
        // Place enemy piece adjacent
        board.getSquares()[5][5] = new Pawn(Color.BLACK);
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 4, 4);
        
        // Should have capture move
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 5 && m.getToCol() == 5)
            .hasSize(1);
    }

    @Test
    void king_cannot_move_to_friendly_piece() {
        Piece king = new King(Color.WHITE);
        board.clearBoard();
        board.getSquares()[4][4] = king;
        
        // Place friendly piece adjacent at (5, 5)
        board.getSquares()[5][5] = new Pawn(Color.WHITE);
        
        List<Move> moves = king.generatePseudoLegalMoves(board, 4, 4);
        
        // King should have 7 moves (8 total neighbors - 1 occupied by friendly piece)
        assertThat(moves).hasSize(7);

        // Verify the specific moves generated (all neighbors except (5,5))
        assertThat(moves)
            .extracting(Move::getToRow, Move::getToCol)
            .containsExactlyInAnyOrder(
                tuple(3, 3), tuple(3, 4), tuple(3, 5),
                tuple(4, 3),              tuple(4, 5),
                tuple(5, 3), tuple(5, 4)
            );
    }
}
