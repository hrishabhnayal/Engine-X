package com.enginex.game.move;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;
import com.enginex.game.pieces.Rook;
import com.enginex.game.rules.CheckDetector;

public class MoveValidator {

    public static boolean isLegal(GameState gameState, Board board, Move move) {
        try {
            Piece piece = board.getPieceAt(move.getFromRow(), move.getFromCol());
            if (piece == null) {
                return false;
            }

            if (piece.getColor() != gameState.getCurrentTurn()) {
                return false;
            }

            if (!isPseudoLegalMove(board, piece, move, move.getMoveType())) {
                return false;
            }

            // en passant and castling moves that need to be checked here since they require game state info
            if (!isSpecialMoveLegal(gameState, board, piece, move, move.getMoveType())) {
                return false;
            }

            Board simulatedBoard = board.copy();
            simulatedBoard.applyMove(move);

            return !CheckDetector.isKingInCheck(simulatedBoard, gameState.getCurrentTurn());
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static boolean isPseudoLegalMove(Board board, Piece piece, Move move, MoveType moveType) {
        return switch (moveType) {
            case KING_SIDE_CASTLE, QUEEN_SIDE_CASTLE -> isCastlingShape(piece, move);
            case EN_PASSANT -> isEnPassantShape(piece, move);
            default -> piece.canPseudoMoveTo(board, move);
        };
    }

    private static boolean isSpecialMoveLegal(
            GameState gameState,
            Board board,
            Piece piece,
            Move move,
            MoveType moveType) {
        return switch (moveType) {
            case KING_SIDE_CASTLE, QUEEN_SIDE_CASTLE -> canCastle(gameState, board, move, moveType);
            case EN_PASSANT -> canEnPassant(gameState, board, piece, move);
            default -> true;
        };
    }

    private static boolean isCastlingShape(Piece piece, Move move) {
        return piece.getType() == PieceType.KING
                && move.getFromRow() == move.getToRow()
                && Math.abs(move.getToCol() - move.getFromCol()) == 2;
    }

    private static boolean isEnPassantShape(Piece piece, Move move) {
        if (!(piece instanceof Pawn)) {
            return false;
        }

        int direction = piece.getColor() == Color.WHITE ? 1 : -1;
        return move.getToRow() - move.getFromRow() == direction
                && Math.abs(move.getToCol() - move.getFromCol()) == 1;
    }

    private static boolean canCastle(GameState gameState, Board board, Move move, MoveType moveType) {
        boolean kingSide = moveType == MoveType.KING_SIDE_CASTLE;
        int sourceRow = move.getFromRow();
        int sourceCol = move.getFromCol();
        int targetCol = kingSide ? sourceCol + 2 : sourceCol - 2;
        Color color = gameState.getCurrentTurn();
        if (!gameState.getCastlingRights().canCastle(color, kingSide)) {
            return false;
        }

        int rookCol = kingSide ? Board.BOARD_SIZE - 1 : 0;
        Piece rook = board.getPieceAt(sourceRow, rookCol);
        if (!(rook instanceof Rook) || rook.getColor() != color) { // if this fails, something is very wrong with the board state/castling rights tracking
            return false;
        }

        // Check if squares between king and rook are empty
        int step = kingSide ? 1 : -1;
        for (int col = sourceCol + step; col != rookCol; col += step) {
            if (board.getPieceAt(sourceRow, col) != null) {
                return false;
            }
        }

        // Check if king doesn't pass through or isn't currently in check
        Color opponent = color == Color.WHITE ? Color.BLACK : Color.WHITE;
        for (int col = sourceCol; col != targetCol + step; col += step) {
            if (CheckDetector.isSquareAttacked(board, sourceRow, col, opponent)) {
                return false;
            }
        }

        return true; 
    }

    private static boolean canEnPassant(GameState gameState, Board board, Piece piece, Move move) {
        /*
            en-passant can only be done on the move immediately following the opponent's double pawn push, 
            and only by the pawn that could have been captured had it moved just one square forward instead of two.
        */
       //TODO: fix this method based on the above comment, current impl seems faulty?
       
        if (!Board.toSquare(move.getToRow(), move.getToCol()).equals(gameState.getEnPassantTargetSquare())) {
            return false;
        }

        Piece capturedPawn = board.getPieceAt(move.getFromRow(), move.getToCol());
        return capturedPawn instanceof Pawn
                && capturedPawn.getColor() != piece.getColor()
                && capturedPawn.getType() == PieceType.PAWN;
    }
}
