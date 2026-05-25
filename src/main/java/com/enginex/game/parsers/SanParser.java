package com.enginex.game.parsers;

import com.enginex.error.InvalidMoveException;
import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.move.Move;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;

public class SanParser {
    /**
     * Converts a move in Standard Algebraic Notation (SAN) to UCI notation.
     * Examples: "e4" -> "e2e4", "Nf3" -> "b1f3", "O-O" -> "e1g1", "exd5" -> "e4d5"
     */
    public static String convertToUci(GameState gameState, String sanMove) {
        return parseSanMove(gameState, sanMove).toUci();
    }

    public static Move parseSanMove(GameState gameState, String sanMove) {
        if (sanMove == null || sanMove.isEmpty()) {
            throw new IllegalArgumentException("Invalid SAN move: " + sanMove);
        }

        // Handle special moves
        if (sanMove.equals("O-O")) {
            return parseCastling(gameState, true);
        }
        if (sanMove.equals("O-O-O")) {
            return parseCastling(gameState, false);
        }

        Board board = gameState.getBoardState();
        Color currentTurn = gameState.getCurrentTurn();
        PieceType movingPieceType = PieceType.PAWN; // default is pawn
        String disambiguator = "";
        String targetSquare;
        Character promotionPiece = null;

        String remaining = sanMove;

        // Remove check/checkmate notation
        remaining = remaining.replaceAll("[+#]$", "");

        // Check for promotion
        if (remaining.contains("=")) {
            int eqIdx = remaining.indexOf("=");
            if (eqIdx == remaining.length() - 1) {
                throw new IllegalArgumentException("Invalid SAN move: " + sanMove);
            }
            promotionPiece = normalizePromotionPiece(remaining.charAt(eqIdx + 1), sanMove);
            remaining = remaining.substring(0, eqIdx);
        }

        // Parse piece type
        if (!remaining.isEmpty() && Character.isUpperCase(remaining.charAt(0))) {
            char pieceChar = remaining.charAt(0);
            movingPieceType = charToPieceType(pieceChar);
            remaining = remaining.substring(1);
        }

        // Parse capture notation
        boolean isCapture = remaining.contains("x");
        if (isCapture) {
            remaining = remaining.replace("x", "");
        }

        // Parse disambiguation (file or rank)
        if (movingPieceType != PieceType.PAWN && remaining.length() >= 3) {
            char firstChar = remaining.charAt(0);
            if ((firstChar >= 'a' && firstChar <= 'h') || (firstChar >= '1' && firstChar <= '8')) {
                disambiguator = remaining.substring(0, 1);
                remaining = remaining.substring(1);
            }
        }

        // For pawns with captures, the disambiguator is the source file
        // ex. "exd5" means a pawn from the 'e' file captures on d5
        if (movingPieceType == PieceType.PAWN && isCapture && remaining.length() == 2 && disambiguator.isEmpty()) {
            disambiguator = sanMove.substring(0, 1);
        }

        // Last 2 characters should be the target square
        if (remaining.length() < 2) {
            throw new IllegalArgumentException("Invalid SAN move: " + sanMove);
        }
        targetSquare = remaining.substring(remaining.length() - 2);
        int[] target = Board.parseSquare(targetSquare);

        return findSourceMove(board, currentTurn, movingPieceType, target[0], target[1], disambiguator, isCapture,
                promotionPiece);
    }

    private static PieceType charToPieceType(char c) {
        return switch (c) {
            case 'K' -> PieceType.KING;
            case 'Q' -> PieceType.QUEEN;
            case 'R' -> PieceType.ROOK;
            case 'B' -> PieceType.BISHOP;
            case 'N' -> PieceType.KNIGHT;
            default -> throw new IllegalArgumentException("Unknown piece: " + c);
        };
    }

    private static Move findSourceMove(
            Board board,
            Color color,
            PieceType pieceType,
            int targetRow,
            int targetCol,
            String disambiguator,
            boolean isCapture,
            Character promotionPiece) {
        java.util.List<Move> possibleSources = new java.util.ArrayList<>();

        // Search the board for pieces that can move to target
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPieceAt(row, col);

                // Check if this is the right piece
                if (piece == null || piece.getColor() != color || piece.getType() != pieceType) {
                    continue;
                }

                Move candidateMove = new Move(row, col, targetRow, targetCol, promotionPiece);

                // Check if piece can move to target
                if (canMoveTo(board, piece, candidateMove, isCapture)) {
                    possibleSources.add(candidateMove);
                }
            }
        }

        // Filter by disambiguator if provided
        if (!disambiguator.isEmpty()) {
            possibleSources = filterByDisambiguator(possibleSources, disambiguator);
        }

        if (possibleSources.isEmpty()) {
            throw new InvalidMoveException("No legal move found for: "
                    + (pieceType != PieceType.PAWN ? pieceType.toString() : "")
                    + " to "
                    + Board.toSquare(targetRow, targetCol));
        }

        if (possibleSources.size() > 1) {
            throw new IllegalArgumentException(
                    "Ambiguous move: multiple pieces can move to " + Board.toSquare(targetRow, targetCol));
        }

        return possibleSources.get(0);
    }

    private static java.util.List<Move> filterByDisambiguator(java.util.List<Move> sources, String disambiguator) {
        return sources.stream().filter(source -> {
            if (disambiguator.matches("[a-h]")) {
                // File disambiguator
                return source.getFromCol() == disambiguator.charAt(0) - 'a';
            } else {
                // Rank disambiguator
                return source.getFromRow() == disambiguator.charAt(0) - '1';
            }
        }).toList();
    }

    private static boolean canMoveTo(Board board, Piece piece, Move move, boolean isCapture) {
        Piece targetPiece = board.getPieceAt(move.getToRow(), move.getToCol());

        // Check if capture matches
        if (isCapture && targetPiece == null) {
            // Could be en passant for pawns
            if (!(piece instanceof Pawn)) {
                return false;
            }
        } else if (!isCapture && targetPiece != null) {
            return false;
        }

        return piece.canPseudoMoveTo(board, move);
    }

    private static Move parseCastling(GameState gameState, boolean kingside) {
        Color color = gameState.getCurrentTurn();
        int row = color == Color.WHITE ? 0 : 7;
        return new Move(row, 4, row, kingside ? 6 : 2);
    }

    private static char normalizePromotionPiece(char promotionPiece, String sanMove) {
        char normalized = Character.toLowerCase(promotionPiece);
        if (normalized != 'n' && normalized != 'b' && normalized != 'r' && normalized != 'q') {
            throw new IllegalArgumentException("Invalid SAN promotion piece: " + sanMove);
        }
        return normalized;
    }
}
