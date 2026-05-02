package com.enginex.game.pieces;

import java.util.List;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

public abstract class Piece {
    protected static final int BOARD_SIZE = Board.BOARD_SIZE;

    private final PieceType type;
    private final Color color;

    public Piece(PieceType type, Color color) {
        this.type = type;
        this.color = color;
    }

    public PieceType getType() {
        return type;
    }

    public Color getColor() {
        return color;
    }

    //TODO: make communication between Board and Piece using chess coordinates instead of row/col indices to reduce dependency on Board's internal representation
    public abstract List<Move> generatePseudoLegalMoves(Board board, int row, int col);// (board, piece's current row, piece's current col)

    public abstract boolean canPseudoMoveTo(Board board, Move candidateMove);

    public boolean canPseudoMoveTo(Board board, String sourceSquare, String targetSquare) {
        int[] source = Board.parseSquare(sourceSquare);
        int[] target = Board.parseSquare(targetSquare);
        return canPseudoMoveTo(board, new Move(source[0], source[1], target[0], target[1]));
    }

    protected boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    protected boolean canOccupy(Board board, int toRow, int toCol) {
        if (!isInBounds(toRow, toCol)) {
            return false;
        }

        Piece target = board.getPieceAt(toRow, toCol);
        return target == null || target.getColor() != color;
    }

    protected boolean isPathClear(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);
        int row = fromRow + rowStep;
        int col = fromCol + colStep;

        while (row != toRow || col != toCol) {
            if (board.getPieceAt(row, col) != null) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }

        return true;
    }

    public abstract String toBoardSymbol();
    public abstract String toFenSymbol();
}
