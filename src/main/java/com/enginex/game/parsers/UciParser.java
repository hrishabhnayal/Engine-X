package com.enginex.game.parsers;

import com.enginex.game.move.Move;

public class UciParser {
    public static Move parseUciMove(String uciMove) {
        if (uciMove == null || uciMove.length() < 4 || uciMove.length() > 5) {
            throw new IllegalArgumentException("Invalid UCI move: " + uciMove);
        }

        int fromCol = uciMove.charAt(0) - 'a';
        int fromRow = uciMove.charAt(1) - '1';
        int toCol = uciMove.charAt(2) - 'a';
        int toRow = uciMove.charAt(3) - '1';
        if (!isInBounds(fromRow, fromCol) || !isInBounds(toRow, toCol)) {
            throw new IllegalArgumentException("Invalid UCI move: " + uciMove);
        }

        Character promotion = null;
        if (uciMove.length() == 5) {
            promotion = Character.toLowerCase(uciMove.charAt(4));
            if (promotion != 'n' && promotion != 'b' && promotion != 'r' && promotion != 'q') {
                throw new IllegalArgumentException("Invalid promotion piece in UCI move: " + uciMove);
            }
        }

        return new Move(fromRow, fromCol, toRow, toCol, promotion);
    }

    private static boolean isInBounds(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
}
