package com.enginex.game.pieces;

import java.util.ArrayList;
import java.util.List;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.move.Move;

public class Rook extends Piece {
    public Rook(Color color) {
        super(PieceType.ROOK, color);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        int[][] Straights = {
            {-1, 0}, {0, 1}, {1, 0}, {0, -1}
        };

        for (int[] direction : Straights) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];
            while (newRow >= 0 && newRow < BOARD_SIZE && newCol >= 0 && newCol < BOARD_SIZE) {
                Piece target = board.getPieceAt(newRow, newCol);
                if (target == null) {
                    moves.add(new Move(row, col, newRow, newCol));
                } else {
                    if (target.getColor() != getColor()) {
                        moves.add(new Move(row, col, newRow, newCol));
                    }
                    break;
                }
                newRow += direction[0];
                newCol += direction[1];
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

        if ((fromRow != toRow && fromCol != toCol) || (fromRow == toRow && fromCol == toCol) || !canOccupy(board, toRow, toCol)) {
            return false;
        }

        return isPathClear(board, fromRow, fromCol, toRow, toCol);
    }

    @Override
    public String toBoardSymbol() {
        return getColor() == Color.WHITE ? "♖" : "♜";
    }

    @Override
    public String toFenSymbol() {
        return getColor() == Color.WHITE ? "R" : "r";
    }
}
