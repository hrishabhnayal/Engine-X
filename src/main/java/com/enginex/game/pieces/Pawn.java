package com.enginex.game.pieces;

import java.util.ArrayList;
import java.util.List;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

public class Pawn extends Piece {
    public Pawn(Color color) {
        super(PieceType.PAWN, color);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        int direction = getColor() == Color.WHITE ? 1 : -1;
        int startRow = getColor() == Color.WHITE ? 1 : 6;

        // Forward move
        int newRow = row + direction;
        if (newRow >= 0 && newRow < 8 && board.getPieceAt(newRow, col) == null) {
            moves.add(new Move(row, col, newRow, col));
            // Double move from start
            if (row == startRow) {
                newRow += direction;
                if (newRow >= 0 && newRow < 8 && board.getPieceAt(newRow, col) == null) {
                    moves.add(new Move(row, col, newRow, col));
                }
            }
        }

        // Captures
        for (int dc = -1; dc <= 1; dc += 2) {
            int newCol = col + dc;
            if (newCol >= 0 && newCol < 8) {
                newRow = row + direction;
                if (newRow >= 0 && newRow < 8) {
                    Piece target = board.getPieceAt(newRow, newCol);
                    if (target != null && target.getColor() != getColor()) {
                        moves.add(new Move(row, col, newRow, newCol));
                    }
                }
            }
        }

        return moves;
    }

    @Override
    public boolean canPseudoMoveTo(Board board, Move candidateMove) {
        int fromRow = candidateMove.getFromRow();
        int fromCol = candidateMove.getFromCol();
        int toRow = candidateMove.getToRow();
        int toCol = candidateMove.getToCol();

        if (!isInBounds(toRow, toCol) || (fromRow == toRow && fromCol == toCol)) {
            return false;
        }

        int direction = getColor() == Color.WHITE ? 1 : -1;
        int startRow = getColor() == Color.WHITE ? 1 : 6;
        int rowDelta = toRow - fromRow;
        int colDelta = toCol - fromCol;
        Piece target = board.getPieceAt(toRow, toCol);

        if (colDelta == 0) {
            if (rowDelta == direction) {
                return target == null;
            }

            if (rowDelta == 2 * direction && fromRow == startRow) {
                return target == null && board.getPieceAt(fromRow + direction, fromCol) == null;
            }

            return false;
        }

        if (Math.abs(colDelta) != 1 || rowDelta != direction) {
            return false;
        }

        if (target != null) {
            return target.getColor() != getColor();
        }

        Piece adjacentPawn = board.getPieceAt(fromRow, toCol);
        return adjacentPawn instanceof Pawn && adjacentPawn.getColor() != getColor();
    }

    @Override
    public String toBoardSymbol() {
        return getColor() == Color.WHITE ? "♙" : "♟";
    }

    @Override
    public String toFenSymbol() {
        return getColor() == Color.WHITE ? "P" : "p";
    }
}
