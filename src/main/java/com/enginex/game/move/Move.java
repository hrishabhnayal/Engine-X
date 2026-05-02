package com.enginex.game.move;

import java.util.Objects;

public class Move {
    // Row = Rank(1,2,3...), Col = File(a,b,c...)
    private final int fromRow;
    private final int fromCol;
    private final int toRow;
    private final int toCol;
    private final Character promotionPiece;
    private MoveType moveType;

    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this(fromRow, fromCol, toRow, toCol, null);
    }

    public Move(int fromRow, int fromCol, int toRow, int toCol, Character promotionPiece) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.promotionPiece = promotionPiece == null ? null : Character.toLowerCase(promotionPiece);
        this.moveType = MoveType.NORMAL;
    }

    
    public int getFromRow() {
        return fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public int getToCol() {
        return toCol;
    }

    public Character getPromotionPiece() {
        return promotionPiece;
    }

    public boolean hasPromotion() {
        return promotionPiece != null;
    }

    public MoveType getMoveType() {
        if (moveType == null) {
            throw new IllegalStateException("Move type has not been set for move: " + toUci());
        }
        return moveType;
    }

    public void setMoveType(MoveType moveType) {
        this.moveType = moveType;
    }

    public String toUci() {
        StringBuilder builder = new StringBuilder(5);
        appendSquare(builder, fromRow, fromCol);
        appendSquare(builder, toRow, toCol);
        if (promotionPiece != null) {
            builder.append(promotionPiece);
        }
        return builder.toString();
    }

    @Override
    public String toString() {
        return toUci();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Move move)) {
            return false;
        }
        return fromRow == move.fromRow
                && fromCol == move.fromCol
                && toRow == move.toRow
                && toCol == move.toCol
                && Objects.equals(promotionPiece, move.promotionPiece);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromRow, fromCol, toRow, toCol, promotionPiece);
    }

    private static void appendSquare(StringBuilder builder, int row, int col) {
        builder.append((char) ('a' + col));
        builder.append((char) ('1' + row));
    }
}
