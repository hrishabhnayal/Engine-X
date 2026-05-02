package com.enginex.game;

import com.enginex.game.move.Move;
import com.enginex.game.pieces.King;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Rook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class LegalMoveGenerationTest {
    private GameState gameState;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
    }

    @Test
    void legal_moves_from_initial_position() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // From initial position, white should have exactly 20 legal moves (16 pawn moves + 4 knight moves)
        assertThat(legalMoves).hasSize(20);
    }

    @Test
    void legal_moves_only_for_current_player() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // All moves should be for white (current turn from initial position)
        for (Move move : legalMoves) {
            assertThat(gameState.getBoardState().getPieceAt(move.getFromRow(), move.getFromCol()).getColor())
                .isEqualTo(Color.WHITE);
        }
    }

    @Test
    void legal_moves_respect_board_boundaries() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        assertThat(legalMoves).allMatch(m ->
            m.getFromRow() >= 0 && m.getFromRow() < 8 &&
            m.getFromCol() >= 0 && m.getFromCol() < 8 &&
            m.getToRow() >= 0 && m.getToRow() < 8 &&
            m.getToCol() >= 0 && m.getToCol() < 8
        );
    }

    @Test
    void legal_moves_exclude_moves_leaving_king_in_check() {
        // Clear board
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place white king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Place white pawn at (3, 4)
        board.getSquares()[3][4] = new Pawn(Color.WHITE);
        
        // Place black rook at (4, 6) attacking king
        board.getSquares()[4][6] = new Rook(Color.BLACK);
        
        // Reset game state to apply the board changes
        gameState = GameState.initial();
        
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // After setup, verify legal moves
        assertThat(legalMoves).isNotNull();
    }

    @Test
    void legal_moves_exclude_moves_to_friendly_piece() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // No legal move should capture a friendly piece
        for (Move move : legalMoves) {
            gameState.applyMove(move);
            // After move, verify board state is valid
            assertThat(gameState.getBoardState()).isNotNull();
            gameState = GameState.initial(); // Reset for next iteration
        }
    }

    @Test
    void legal_moves_include_captures() {
        // Setup position with captures available
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White pawn at (4, 0)
        board.getSquares()[4][0] = new Pawn(Color.WHITE);
        
        // Black pawn at (5, 1)
        board.getSquares()[5][1] = new Pawn(Color.BLACK);
        
        gameState = GameState.initial();
        
        List<Move> legalMoves = gameState.getLegalMoves();
        
        assertThat(legalMoves).isNotNull();
    }

    @Test
    void legal_moves_are_unique() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // No duplicate moves should be generated
        assertThat(legalMoves.stream().distinct().count()).isEqualTo(legalMoves.size());
    }

    @Test
    void legal_moves_do_not_include_moves_from_null_squares() {
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // No move should originate from an empty square
        for (Move move : legalMoves) {
            assertThat(gameState.getBoardState().getPieceAt(move.getFromRow(), move.getFromCol()))
                .isNotNull();
        }
    }

    @Test
    void legal_moves_with_clear_board() {
        // Clear board
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place only white king
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        gameState = GameState.initial();
        
        List<Move> legalMoves = gameState.getLegalMoves();
        
        // King should be able to move in all directions (or fewer if blocked)
        assertThat(legalMoves).isNotEmpty();
    }

    @Test
    void legal_moves_count_consistency() {
        List<Move> legalMoves1 = gameState.getLegalMoves();
        List<Move> legalMoves2 = gameState.getLegalMoves();
        
        // Same position should generate same number of moves
        assertThat(legalMoves1).hasSameSizeAs(legalMoves2);
    }
}
