package com.enginex.game.rules;

import com.enginex.game.Color;

public class CastlingRights {
    private boolean whiteKingSide = true;
    private boolean whiteQueenSide = true;
    private boolean blackKingSide = true;
    private boolean blackQueenSide = true;

    public CastlingRights copy() {
        CastlingRights copy = new CastlingRights();
        copy.whiteKingSide = whiteKingSide;
        copy.whiteQueenSide = whiteQueenSide;
        copy.blackKingSide = blackKingSide;
        copy.blackQueenSide = blackQueenSide;
        return copy;
    }

    public boolean canCastle(Color color, boolean kingSide) {
        if (color == Color.WHITE) {
            return kingSide ? whiteKingSide : whiteQueenSide;
        }
        return kingSide ? blackKingSide : blackQueenSide;
    }

    public void revokeKingSide(Color color) {
        if (color == Color.WHITE) {
            whiteKingSide = false;
        } else {
            blackKingSide = false;
        }
    }

    public void revokeQueenSide(Color color) {
        if (color == Color.WHITE) {
            whiteQueenSide = false;
        } else {
            blackQueenSide = false;
        }
    }

    public void revokeAll(Color color) {
        revokeKingSide(color);
        revokeQueenSide(color);
    }
}
