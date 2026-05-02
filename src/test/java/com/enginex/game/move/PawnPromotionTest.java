package com.enginex.game.move;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.Rook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PawnPromotionTest {
    private GameState gameState;
    private Board board;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
        board = gameState.getBoardState();
    }

    @Test
    void white_pawn_promotion_at_rank_8() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place white pawn at rank 7 (row=6, col=0)
        Piece whitePawn = new Pawn(Color.WHITE);
        board.getSquares()[6][0] = whitePawn;
        
        // Generate moves for pawn moving to rank 8 (row=7)
        List<Move> moves = whitePawn.generatePseudoLegalMoves(board, 6, 0);
        
        // Should have a move to rank 8
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 7 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void black_pawn_promotion_at_rank_1() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place black pawn at rank 2 (row=1, col=0)
        Piece blackPawn = new Pawn(Color.BLACK);
        board.getSquares()[1][0] = blackPawn;
        
        // Generate moves for pawn moving to rank 1 (row=0)
        List<Move> moves = blackPawn.generatePseudoLegalMoves(board, 1, 0);
        
        // Should have a move to rank 1
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 0 && m.getToCol() == 0)
            .hasSize(1);
    }

    @Test
    void white_pawn_promotion_capture_to_rank_8() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place white pawn at rank 7, file a (row=6, col=0)
        Piece whitePawn = new Pawn(Color.WHITE);
        board.getSquares()[6][0] = whitePawn;
        
        // Place black piece at rank 8, file b (row=7, col=1) for diagonal capture
        Piece blackPiece = new Rook(Color.BLACK);
        board.getSquares()[7][1] = blackPiece;
        
        // Generate moves
        List<Move> moves = whitePawn.generatePseudoLegalMoves(board, 6, 0);
        
        // Should have capture move to rank 8
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 7 && m.getToCol() == 1)
            .hasSize(1);
    }

    @Test
    void black_pawn_promotion_capture_to_rank_1() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Place black pawn at rank 2, file a (row=1, col=0)
        Piece blackPawn = new Pawn(Color.BLACK);
        board.getSquares()[1][0] = blackPawn;
        
        // Place white piece at rank 1, file b (row=0, col=1) for diagonal capture
        Piece whitePiece = new Rook(Color.WHITE);
        board.getSquares()[0][1] = whitePiece;
        
        // Generate moves
        List<Move> moves = blackPawn.generatePseudoLegalMoves(board, 1, 0);
        
        // Should have capture move to rank 1
        assertThat(moves)
            .filteredOn(m -> m.getToRow() == 0 && m.getToCol() == 1)
            .hasSize(1);
    }

    @Test
    void promotion_move_can_specify_queen() {
        // Create a move with promotion to queen
        Move promotionMove = new Move(6, 0, 7, 0, 'q');
        
        assertThat(promotionMove.hasPromotion()).isTrue();
        assertThat(promotionMove.getPromotionPiece()).isEqualTo('q');
    }

    @Test
    void promotion_move_can_specify_rook() {
        Move promotionMove = new Move(6, 0, 7, 0, 'r');
        
        assertThat(promotionMove.hasPromotion()).isTrue();
        assertThat(promotionMove.getPromotionPiece()).isEqualTo('r');
    }

    @Test
    void promotion_move_can_specify_bishop() {
        Move promotionMove = new Move(6, 0, 7, 0, 'b');
        
        assertThat(promotionMove.hasPromotion()).isTrue();
        assertThat(promotionMove.getPromotionPiece()).isEqualTo('b');
    }

    @Test
    void promotion_move_can_specify_knight() {
        Move promotionMove = new Move(6, 0, 7, 0, 'n');
        
        assertThat(promotionMove.hasPromotion()).isTrue();
        assertThat(promotionMove.getPromotionPiece()).isEqualTo('n');
    }

    @Test
    void promotion_piece_case_insensitive() {
        Move promotionMoveUppercase = new Move(6, 0, 7, 0, 'Q');
        Move promotionMoveLowercase = new Move(6, 0, 7, 0, 'q');
        
        assertThat(promotionMoveUppercase.getPromotionPiece()).isEqualTo('q');
        assertThat(promotionMoveLowercase.getPromotionPiece()).isEqualTo('q');
    }

    @Test
    void non_promotion_move_has_no_promotion() {
        Move normalMove = new Move(4, 0, 5, 0);
        
        assertThat(normalMove.hasPromotion()).isFalse();
        assertThat(normalMove.getPromotionPiece()).isNull();
    }
}
