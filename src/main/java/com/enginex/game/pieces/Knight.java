package com.enginex.game.pieces;

import java.util.ArrayList;
import java.util.List;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

public class Knight extends Piece {
    public Knight(Color color) {
        super(PieceType.KNIGHT, color);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, int row, int col) {
        //TODO: think of a different way to generate knight moves without hardcoding the 8 possible moves?
        List<Move> moves = new ArrayList<>();
        int[][] twoAndHalfCoord = {
            {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
            {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
        };
        for (int[] coord : twoAndHalfCoord) {
            int newRow = row + coord[0];
            int newCol = col + coord[1];
            if (canOccupy(board, newRow, newCol)) {
                //TODO: add move type ??
                moves.add(new Move(row, col, newRow, newCol));
            }
        }
        return moves;
    }

    @Override
    public boolean canPseudoMoveTo(Board board, Move candidateMove) {
        int rowDelta = Math.abs(candidateMove.getToRow() - candidateMove.getFromRow());
        int colDelta = Math.abs(candidateMove.getToCol() - candidateMove.getFromCol());

        return ((rowDelta == 2 && colDelta == 1) || (rowDelta == 1 && colDelta == 2))
                && canOccupy(board, candidateMove.getToRow(), candidateMove.getToCol());
    }

    @Override
    public String toBoardSymbol() {
        return getColor() == Color.WHITE ? "♘" : "♞";
    }

    @Override
    public String toFenSymbol() {
        return getColor() == Color.WHITE ? "N" : "n";
    }
}
