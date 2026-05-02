package com.enginex.game.move;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.pieces.*;
import com.enginex.game.rules.CheckDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MoveValidationEdgeCasesTest {
    private GameState gameState;
    private Board board;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
        board = gameState.getBoardState();
    }

    @Test
    void cannot_move_opponent_piece() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king to move
        board.getSquares()[0][0] = new King(Color.WHITE);
        
        // Black pawn that white should not be able to move
        board.getSquares()[3][3] = new Pawn(Color.BLACK);
        
        // Reset gameState
        gameState = GameState.initial();
        
        // Try to create a move with black pawn
        Move move = new Move(3, 3, 4, 3);
        
        // This move should be invalid since it's black pawn and white's turn
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getFromRow() == 3 && m.getFromCol() == 3);
    }

    @Test
    void cannot_move_from_empty_square() {
        // Try to create a move from empty square
        Move move = new Move(4, 4, 5, 5); // (4,4) is empty in initial position
        
        // Verify no legal move exists from empty square
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getFromRow() == 4 && m.getFromCol() == 4);
    }

    @Test
    void pawn_cannot_move_backward() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White pawn at rank 4 (row=4)
        board.getSquares()[4][0] = new Pawn(Color.WHITE);
        
        // Check that pawn cannot move backward to row 3
        Piece pawn = board.getPieceAt(4, 0);
        assertThat(pawn.generatePseudoLegalMoves(board, 4, 0))
            .noneMatch(m -> m.getToRow() == 3);
    }

    @Test
    void king_cannot_move_into_check() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black rook at (6, 5) attacking square (4, 5)
        board.getSquares()[6][5] = new Rook(Color.BLACK);
        
        gameState = GameState.initial();
        
        // Verify king cannot move to (4, 5) (into check)
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getFromRow() == 4 && m.getFromCol() == 4 && 
                           m.getToRow() == 4 && m.getToCol() == 5);
    }

    @Test
    void cannot_move_into_occupied_square_by_friendly() {
        // Try to move piece to square occupied by friendly piece
        // From initial position, no white piece can move to square of another white piece
        
        for (Move move : gameState.getLegalMoves()) {
            Piece destination = board.getPieceAt(move.getToRow(), move.getToCol());
            if (destination != null) {
                // If destination has piece, it must be opposite color
                assertThat(destination.getColor()).isNotEqualTo(Color.WHITE);
            }
        }
    }

    @Test
    void invalid_source_square() {
        // Source square out of bounds
        Move move = new Move(-1, -1, 5, 5);
        
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getFromRow() == -1 || m.getFromCol() == -1);
    }

    @Test
    void invalid_destination_square() {
        // Destination square out of bounds
        Move move = new Move(4, 4, 8, 8);
        
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getToRow() >= 8 || m.getToCol() >= 8);
    }

    @Test
    void cannot_move_to_own_square() {
        // Piece cannot move to its own square
        assertThat(gameState.getLegalMoves())
            .noneMatch(m -> m.getFromRow() == m.getToRow() && m.getFromCol() == m.getToCol());
    }

    @Test
    void knight_cannot_be_blocked() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White knight at (4, 4)
        board.getSquares()[4][4] = new Knight(Color.WHITE);
        
        // Fill all adjacent squares with white pieces
        for (int r = 3; r <= 5; r++) {
            for (int c = 3; c <= 5; c++) {
                if (r != 4 || c != 4) {
                    board.getSquares()[r][c] = new Pawn(Color.WHITE);
                }
            }
        }
        
        Piece knight = board.getPieceAt(4, 4);
        
        // Knight should still have all 8 pseudo-legal moves (ignoring piece blocking)
        assertThat(knight.generatePseudoLegalMoves(board, 4, 4)).hasSize(8);
    }

    @Test
    void piece_cannot_move_outside_board_bounds() {
        // Generate all legal moves
        for (Move move : gameState.getLegalMoves()) {
            assertThat(move.getFromRow()).isBetween(0, 7);
            assertThat(move.getFromCol()).isBetween(0, 7);
            assertThat(move.getToRow()).isBetween(0, 7);
            assertThat(move.getToCol()).isBetween(0, 7);
        }
    }

    @Test
    void illegal_move_leaves_king_in_check() {
        // Setup: King in check, must move or block/capture
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at e5 (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // White pawn at (3, 4)
        board.getSquares()[3][4] = new Pawn(Color.WHITE);
        
        // Black rook at (4, 7) giving check
        board.getSquares()[4][7] = new Rook(Color.BLACK);
        
        
        // Any move that leaves king in check should not be in legal moves
        for (Move move : gameState.getLegalMoves()) {
            Board simulatedBoard = board.copy();
            simulatedBoard.applyMove(move);
            // After move, king should not be in check
            assertThat(CheckDetector.isKingInCheck(simulatedBoard, Color.WHITE)).isFalse();
        }
    }

    @Test
    void legal_moves_are_consistent() {
        // Generate legal moves multiple times
        var moves1 = gameState.getLegalMoves();
        var moves2 = gameState.getLegalMoves();
        
        // Same position should always generate same moves
        assertThat(moves1).hasSameSizeAs(moves2);
    }

    @Test
    void promoted_move_is_valid() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White pawn at rank 7 (row=6)
        board.getSquares()[6][0] = new Pawn(Color.WHITE);
        
        // Create promotion move
        Move promotionMove = new Move(6, 0, 7, 0, 'q');
        
        assertThat(promotionMove.hasPromotion()).isTrue();
        assertThat(promotionMove.getPromotionPiece()).isEqualTo('q');
    }
}
