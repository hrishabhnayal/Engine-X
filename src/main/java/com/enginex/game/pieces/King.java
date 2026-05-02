package com.enginex.game.pieces;

import java.util.ArrayList;
import java.util.List;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

public class King extends Piece {
    public King(Color color) {
        super(PieceType.KING, color);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        int[][] allDirections = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1}, {0, 1},
            {1, -1}, {1, 0}, {1, 1}
        };

        for (int[] direction : allDirections) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];
            if (newRow >= 0 && newRow < BOARD_SIZE && newCol >= 0 && newCol < BOARD_SIZE) {
                Piece target = board.getPieceAt(newRow, newCol);
                if (target == null || target.getColor() != getColor()) {
                    moves.add(new Move(row, col, newRow, newCol));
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
        int rowDelta = Math.abs(toRow - fromRow);
        int colDelta = Math.abs(toCol - fromCol);

        if (rowDelta <= 1 && colDelta <= 1 && (rowDelta != 0 || colDelta != 0)) {
            return canOccupy(board, toRow, toCol);
        }

        if (fromRow != toRow || colDelta != 2) {
            return false;
        }

        int rookCol = toCol > fromCol ? BOARD_SIZE - 1 : 0;
        Piece rook = board.getPieceAt(fromRow, rookCol);
        if (!(rook instanceof Rook) || rook.getColor() != getColor()) {
            return false;
        }

        return isPathClear(board, fromRow, fromCol, fromRow, rookCol);
    }

    @Override
    public String toBoardSymbol() {
        return getColor() == Color.WHITE ? "♔" : "♚";
    }

    @Override
    public String toFenSymbol() {
        return getColor() == Color.WHITE ? "K" : "k";
    }
}
