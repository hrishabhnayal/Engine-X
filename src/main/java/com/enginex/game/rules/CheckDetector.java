package com.enginex.game.rules;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;


public class CheckDetector {

    public static boolean isSquareAttacked(Board board, int row, int col, Color byColor) {
        //TODO: optimize?
        Piece piece = board.getPieceAt(row, col);
        if (piece != null && piece.getColor() == byColor) {
            return false; // can't be attacked by own piece
        }
        // Check for pawn attacks
        int pawnDirection = byColor == Color.WHITE ? -1 : 1;
        int[] pawnCols = {col - 1, col + 1};
        for (int pawnCol : pawnCols) {
            if (board.getPieceAt(row + pawnDirection, pawnCol) instanceof Pawn
                    && board.getPieceAt(row + pawnDirection, pawnCol).getColor() == byColor) {
                return true;
            }
        }
        // Check for knight attacks
        int[][] knightMoves = {
                {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
                {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
        };
        for (int[] move : knightMoves) {
            int r = row + move[0], c = col + move[1];
            if (board.getPieceAt(r, c) != null
                    && board.getPieceAt(r, c).getType() == PieceType.KNIGHT
                    && board.getPieceAt(r, c).getColor() == byColor) {
                return true;
            }
        }
        // Check for bishop/queen diagonal attacks
        int[][] diagonalDirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        for (int[] dir : diagonalDirs) {
            for (int i = 1; i < Board.BOARD_SIZE; i++) {    
                int r = row + dir[0] * i, c = col + dir[1] * i;
                if (board.getPieceAt(r, c) != null) {
                    if ((board.getPieceAt(r, c).getType() == PieceType.BISHOP
                            || board.getPieceAt(r, c).getType() == PieceType.QUEEN)
                            && board.getPieceAt(r, c).getColor() == byColor) {
                        return true;
                    }
                    break; // blocked by another piece
                }
            }
        }
        // Check for rook/queen straight attacks
        int[][] straightDirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : straightDirs) {
            for (int i = 1; i < Board.BOARD_SIZE; i++) {
                int r = row + dir[0] * i, c = col + dir[1] * i;
                if (board.getPieceAt(r, c) != null) {
                    if ((board.getPieceAt(r, c).getType() == PieceType.ROOK
                            || board.getPieceAt(r, c).getType() == PieceType.QUEEN)
                            && board.getPieceAt(r, c).getColor() == byColor) {
                        return true;
                    }
                    break; // blocked by another piece
                }
            }
        }
        // Check for king attacks
        int[][] kingMoves = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        }; 
        for (int[] move : kingMoves) {
            int r = row + move[0], c = col + move[1];
            if (board.getPieceAt(r, c) != null
                    && board.getPieceAt(r, c).getType() == PieceType.KING
                    && board.getPieceAt(r, c).getColor() == byColor) {
                return true;
            }
        }
        return false;
    }

    public static boolean isKingInCheck(Board board, Color kingColor) {
        // Find king position
        int kingRow = -1, kingCol = -1;
        for (int r = 0; r < Board.BOARD_SIZE; r++) {
            for (int c = 0; c < Board.BOARD_SIZE; c++) {
                Piece p = board.getPieceAt(r, c);
                if (p != null && p.getType() == PieceType.KING && p.getColor() == kingColor) {
                    kingRow = r;
                    kingCol = c;
                    break;
                }
            }
            if (kingRow != -1) break;
        }
        if (kingRow == -1) return false; // No king?

        Color opponent = kingColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        return isSquareAttacked(board, kingRow, kingCol, opponent);
    }
}
