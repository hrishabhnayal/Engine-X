package com.enginex.game.rules;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;
import com.enginex.game.move.MoveClassifier;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;

import java.util.ArrayList;
import java.util.List;

public class GameFinishedChecks {

    /**
     * Checks if the opponent of {@code currentTurn} is in checkmate.
     * Called after a move is applied but before the turn is flipped,
     * so {@code currentTurn} is the side that just moved and the opponent
     * is the side that must move next.
     *
     * @param board       the board after the last move was applied
     * @param currentTurn the color of the player who just moved
     * @return true if the opponent has no legal moves and their king is in check
     */
    public static boolean isCheckmate(Board board, Color currentTurn) {
        Color opponent = opponent(currentTurn);
        // Checkmate: king is in check AND no legal move escapes it
        return CheckDetector.isKingInCheck(board, opponent)
                && hasNoLegalMoves(board, opponent);
    }

    /**
     * Checks if the opponent of {@code currentTurn} is in stalemate.
     *
     * @param board       the board after the last move was applied
     * @param currentTurn the color of the player who just moved
     * @return true if the opponent has no legal moves and their king is NOT in
     *         check
     */
    public static boolean isStalemate(Board board, Color currentTurn) {
        Color opponent = opponent(currentTurn);
        // Stalemate: king is NOT in check AND no legal move is available
        return !CheckDetector.isKingInCheck(board, opponent)
                && hasNoLegalMoves(board, opponent);
    }

    /**
     * Checks whether the remaining material on the board is insufficient for
     * either side to deliver checkmate by any sequence of legal moves.
     *
     * This is as per FIDE rules
     * 
     * <p>
     * The following configurations are draws by insufficient material:
     * <ul>
     * <li>King vs King</li>
     * <li>King + Bishop vs King</li>
     * <li>King + Knight vs King</li>
     * <li>King + Bishop vs King + Bishop, both bishops on the same color
     * square</li>
     * </ul>
     *
     * @param board the current board state
     * @return true if neither side can force checkmate
     */
    public static boolean isInsufficientMaterial(Board board) {
        List<Piece> whitePieces = new ArrayList<>();
        List<Piece> blackPieces = new ArrayList<>();

        // Track bishop square colors for the K+B vs K+B case
        int whiteBishopSquareColor = -1; // -1 = not yet found; 0 = light; 1 = dark
        int blackBishopSquareColor = -1;

        for (int row = 0; row < Board.BOARD_SIZE; row++) {
            for (int col = 0; col < Board.BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null)
                    continue;

                if (piece.getColor() == Color.WHITE) {
                    whitePieces.add(piece);
                    if (piece.getType() == PieceType.BISHOP) {
                        whiteBishopSquareColor = (row + col) % 2;
                    }
                } else {
                    blackPieces.add(piece);
                    if (piece.getType() == PieceType.BISHOP) {
                        blackBishopSquareColor = (row + col) % 2;
                    }
                }
            }
        }

        // Any pawns, rooks, or queens means checkmate is theoretically possible
        if (hasMatingPiece(whitePieces) || hasMatingPiece(blackPieces)) {
            return false;
        }

        int whitePieceCount = whitePieces.size();
        int blackPieceCount = blackPieces.size();

        // K vs K
        if (whitePieceCount == 1 && blackPieceCount == 1) {
            return true;
        }

        // K+minor vs K (either side)
        if (whitePieceCount == 2 && blackPieceCount == 1 && hasSingleMinor(whitePieces)) {
            return true;
        }
        if (blackPieceCount == 2 && whitePieceCount == 1 && hasSingleMinor(blackPieces)) {
            return true;
        }

        // K+B vs K+B, both bishops on the same color square
        if (whitePieceCount == 2 && blackPieceCount == 2
                && hasSingleBishop(whitePieces) && hasSingleBishop(blackPieces)
                && whiteBishopSquareColor == blackBishopSquareColor) {
            return true;
        }

        return false;
    }

    private static Color opponent(Color color) {
        return color == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    /**
     * Returns true when the given side has no legal move on the board.
     * We generate pseudo-legal moves for every piece of that color, then
     * verify legality by simulating each move and checking whether the king
     * remains safe.
     */
    private static boolean hasNoLegalMoves(Board board, Color color) {
        for (int row = 0; row < Board.BOARD_SIZE; row++) {
            for (int col = 0; col < Board.BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                for (Move candidate : piece.generatePseudoLegalMoves(board, row, col)) {
                    candidate.setMoveType(MoveClassifier.classify(board, piece, candidate));
                    Board simulated = board.copy();
                    simulated.applyMove(candidate);
                    if (!CheckDetector.isKingInCheck(simulated, color)) {
                        return false; // At least one legal move exists
                    }
                }
            }
        }
        return true;
    }

    /**
     * True if the piece list contains any pawn, rook, or queen (pieces that can
     * force mate).
     */
    private static boolean hasMatingPiece(List<Piece> pieces) {
        for (Piece p : pieces) {
            PieceType t = p.getType();
            if (t == PieceType.PAWN || t == PieceType.ROOK || t == PieceType.QUEEN) {
                return true;
            }
        }
        return false;
    }

    /**
     * True if the piece list contains exactly one minor piece (knight or bishop)
     * plus the king.
     */
    private static boolean hasSingleMinor(List<Piece> pieces) {
        if (pieces.size() != 2)
            return false;
        for (Piece p : pieces) {
            if (p.getType() == PieceType.KNIGHT || p.getType() == PieceType.BISHOP) {
                return true;
            }
        }
        return false;
    }

    /** True if the piece list contains exactly one bishop plus the king. */
    private static boolean hasSingleBishop(List<Piece> pieces) {
        if (pieces.size() != 2)
            return false;
        for (Piece p : pieces) {
            if (p.getType() == PieceType.BISHOP) {
                return true;
            }
        }
        return false;
    }
}
