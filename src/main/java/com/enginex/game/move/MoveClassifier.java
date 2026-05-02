package com.enginex.game.move;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;

public final class MoveClassifier {
    private MoveClassifier() {
    }

    public static MoveType classify(Board board, Piece piece, Move move) {
        if (board == null || piece == null || move == null) {
            throw new IllegalArgumentException("Board, piece, source, and target are required to classify a move");
        }

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        if (piece.getType() == PieceType.KING && fromRow == toRow && Math.abs(toCol - fromCol) == 2) {
            // must move king , currently does not support moving rook to detect castling
            return toCol > fromCol ? MoveType.KING_SIDE_CASTLE : MoveType.QUEEN_SIDE_CASTLE;
        }

        Piece targetPiece = board.getPieceAt(toRow, toCol);
        boolean isCapture = targetPiece != null && targetPiece.getColor() != piece.getColor();

        if (piece.getType() == PieceType.PAWN) {
            int direction = piece.getColor() == Color.WHITE ? 1 : -1;
            boolean diagonalAdvance = toRow - fromRow == direction && Math.abs(toCol - fromCol) == 1;
            if (diagonalAdvance && targetPiece == null) {
                return MoveType.EN_PASSANT;
            }

            boolean promotionRank = toRow == (piece.getColor() == Color.WHITE ? Board.BOARD_SIZE - 1 : 0);
            if (promotionRank) {
                return isCapture ? MoveType.PROMOTION_CAPTURE : MoveType.PROMOTION;
            }
        }

        return isCapture ? MoveType.CAPTURE : MoveType.NORMAL;
    }
}
