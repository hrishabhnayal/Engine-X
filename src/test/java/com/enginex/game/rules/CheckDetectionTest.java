package com.enginex.game.rules;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class CheckDetectionTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void white_king_in_check_from_black_pawn() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE); //e5
        
        // Black pawn at d6 to attack king
        board.getSquares()[5][3] = new Pawn(Color.BLACK); //d6
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void white_king_in_check_from_black_knight() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black knight at (5, 6) to attack king
        board.getSquares()[5][6] = new Knight(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void white_king_in_check_from_black_bishop() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black bishop at (6, 6) on diagonal
        board.getSquares()[6][6] = new Bishop(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void white_king_in_check_from_black_rook() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black rook at (4, 6) on same rank
        board.getSquares()[4][6] = new Rook(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void white_king_in_check_from_black_queen() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black queen at (6, 6) on diagonal
        board.getSquares()[6][6] = new Queen(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void white_king_not_in_check_no_attackers() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4) with no attackers
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isFalse();
    }

    @Test
    void white_king_not_in_check_piece_blocked() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Black bishop at (6, 6) but piece blocks at (5, 5)
        board.getSquares()[5][5] = new Pawn(Color.WHITE);
        board.getSquares()[6][6] = new Bishop(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isFalse();
    }

    @Test
    void white_king_not_in_check_friendly_attackers_ignored() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // White bishop (friendly) at (6, 6)
        board.getSquares()[6][6] = new Bishop(Color.WHITE);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isFalse();
    }

    @Test
    void black_king_in_check_from_white_pawn() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Black king at (4, 4)
        board.getSquares()[4][4] = new King(Color.BLACK); //e5
        
        // White pawn at d4 to attack king
        board.getSquares()[3][3] = new Pawn(Color.WHITE); //d4
        
        assertThat(CheckDetector.isKingInCheck(board, Color.BLACK)).isTrue();
    }

    @Test
    void king_in_check_from_multiple_pieces() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // White king at (4, 4)
        board.getSquares()[4][4] = new King(Color.WHITE);
        
        // Multiple black pieces attacking
        board.getSquares()[3][3] = new Pawn(Color.BLACK);
        board.getSquares()[4][6] = new Rook(Color.BLACK);
        
        assertThat(CheckDetector.isKingInCheck(board, Color.WHITE)).isTrue();
    }

    @Test
    void square_attacked_verification() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Black bishop at (6, 6)
        board.getSquares()[6][6] = new Bishop(Color.BLACK);
        
        // Square (4, 4) should be attacked by bishop at (6, 6)
        assertThat(CheckDetector.isSquareAttacked(board, 4, 4, Color.BLACK)).isTrue();
    }

    @Test
    void square_not_attacked_by_blocked_piece() {
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getSquares()[r][c] = null;
            }
        }
        
        // Black bishop at (6, 6)
        board.getSquares()[6][6] = new Bishop(Color.BLACK); //g7
        
        // Blocking piece at (5, 5)
        board.getSquares()[5][5] = new Pawn(Color.BLACK); //f6
        
        // Square (3, 3)-> d4 should NOT be attacked
        assertThat(CheckDetector.isSquareAttacked(board, 3, 3, Color.BLACK)).isFalse();
    }
}
