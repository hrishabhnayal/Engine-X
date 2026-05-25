package com.enginex.game.parsers;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.pieces.Piece;

public final class FenSerializer {
    private FenSerializer() {
    }

    public static String toFen(GameState gameState) {
        StringBuilder fen = new StringBuilder();
        appendPiecePlacement(fen, gameState.getBoardState());
        fen.append(' ')
                .append(gameState.getCurrentTurn() == Color.WHITE ? 'w' : 'b')
                .append(' ')
                .append(buildCastlingRights(gameState))
                .append(' ')
                .append(gameState.getEnPassantTargetSquare() == null ? "-" : gameState.getEnPassantTargetSquare())
                .append(' ')
                .append(gameState.getHalfmoveClock())
                .append(' ')
                .append(gameState.getFullmoveNumber());
        return fen.toString();
    }

    private static void appendPiecePlacement(StringBuilder fen, Board board) {
        for (int row = Board.BOARD_SIZE - 1; row >= 0; row--) {
            int emptySquares = 0;
            for (int col = 0; col < Board.BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null) {
                    emptySquares++;
                    continue;
                }

                if (emptySquares > 0) {
                    fen.append(emptySquares);
                    emptySquares = 0;
                }
                fen.append(piece.toFenSymbol());
            }

            if (emptySquares > 0) {
                fen.append(emptySquares);
            }

            if (row > 0) {
                fen.append('/');
            }
        }
    }

    private static String buildCastlingRights(GameState gameState) {
        StringBuilder rights = new StringBuilder(4);
        if (gameState.getCastlingRights().canCastle(Color.WHITE, true)) {
            rights.append('K');
        }
        if (gameState.getCastlingRights().canCastle(Color.WHITE, false)) {
            rights.append('Q');
        }
        if (gameState.getCastlingRights().canCastle(Color.BLACK, true)) {
            rights.append('k');
        }
        if (gameState.getCastlingRights().canCastle(Color.BLACK, false)) {
            rights.append('q');
        }
        return rights.isEmpty() ? "-" : rights.toString();
    }
}
