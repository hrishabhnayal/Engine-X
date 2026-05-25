package com.enginex.game;

import com.enginex.game.move.Move;
import com.enginex.game.move.MoveType;
import com.enginex.game.parsers.UciParser;
import com.enginex.game.pieces.Bishop;
import com.enginex.game.pieces.King;
import com.enginex.game.pieces.Knight;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.Queen;
import com.enginex.game.pieces.Rook;

public class Board {
    // TODO: Move and Board seem tightly coupled? fix them if needed
    public static final int BOARD_SIZE = 8;

    private final Piece[][] squares;

    public Board() {
        this.squares = new Piece[BOARD_SIZE][BOARD_SIZE];
        initializeBoard();
    }

    public Board(Piece[][] squares) {
        this();
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(squares[row], 0, this.squares[row], 0, BOARD_SIZE);
        }
    }

    public Piece[][] getBoardArray() {
        return squares;
    }

    public Piece getPieceAt(int row, int col) {
        if (!isInBounds(row, col)) {
            return null;
        }
        return squares[row][col];
    }

    public Piece getPieceAt(String square) {
        int[] coordinates = parseSquare(square);
        return getPieceAt(coordinates[0], coordinates[1]);
    }

    public void setPieceAt(int row, int col, Piece piece) {
        if (!isInBounds(row, col)) {
            throw new IllegalArgumentException("Square out of bounds: " + row + "," + col);
        }
        squares[row][col] = piece;
    }

    public String getPositionHash() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = squares[row][col];
                sb.append(piece == null ? "." : piece.toFenSymbol());
            }
        }
        return sb.toString();
    }

    private void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = getPieceAt(fromRow, fromCol);
        if (piece == null) {
            throw new IllegalStateException("No piece at source square: " + toSquare(fromRow, fromCol));
        }
        setPieceAt(toRow, toCol, piece);
        setPieceAt(fromRow, fromCol, null);
    }

    public void applyMove(String uciMove) {
        applyMove(UciParser.parseUciMove(uciMove));
    }

    public void applyMove(Move move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();
        Piece movingPiece = getPieceAt(move.getFromRow(), move.getFromCol());

        MoveType moveType = move.getMoveType();

        if (moveType == MoveType.KING_SIDE_CASTLE || moveType == MoveType.QUEEN_SIDE_CASTLE) {
            int rookFromCol = moveType == MoveType.KING_SIDE_CASTLE ? BOARD_SIZE - 1 : 0;
            int rookToCol = moveType == MoveType.KING_SIDE_CASTLE ? toCol - 1 : toCol + 1;

            // move rook, king will be moved in the normal move application logic below
            movePiece(fromRow, rookFromCol, toRow, rookToCol); // fromRow and toRow are the same for castling
        }

        if (moveType == MoveType.EN_PASSANT) {
            squares[fromRow][toCol] = null;
        }

        if (moveType == MoveType.PROMOTION || moveType == MoveType.PROMOTION_CAPTURE) {
            char promotion = move.hasPromotion() ? move.getPromotionPiece() : 'q';
            squares[toRow][toCol] = createPromotionPiece(promotion, movingPiece.getColor());
            squares[fromRow][fromCol] = null;
            return;
        }

        movePiece(fromRow, fromCol, toRow, toCol);
    }

    private void initializeBoard() {

        setPieceAt(7, 0, new Rook(Color.BLACK));
        setPieceAt(7, 1, new Knight(Color.BLACK));
        setPieceAt(7, 2, new Bishop(Color.BLACK));
        setPieceAt(7, 3, new Queen(Color.BLACK));
        setPieceAt(7, 4, new King(Color.BLACK));
        setPieceAt(7, 5, new Bishop(Color.BLACK));
        setPieceAt(7, 6, new Knight(Color.BLACK));
        setPieceAt(7, 7, new Rook(Color.BLACK));

        for (int file = 0; file < BOARD_SIZE; file++) {
            setPieceAt(6, file, new Pawn(Color.BLACK));
        }

        for (int rank = 2; rank < 6; rank++) {
            for (int file = 0; file < BOARD_SIZE; file++) {
                setPieceAt(rank, file, null);
            }
        }

        for (int file = 0; file < BOARD_SIZE; file++) {
            setPieceAt(1, file, new Pawn(Color.WHITE));
        }

        setPieceAt(0, 0, new Rook(Color.WHITE));
        setPieceAt(0, 1, new Knight(Color.WHITE));
        setPieceAt(0, 2, new Bishop(Color.WHITE));
        setPieceAt(0, 3, new Queen(Color.WHITE));
        setPieceAt(0, 4, new King(Color.WHITE));
        setPieceAt(0, 5, new Bishop(Color.WHITE));
        setPieceAt(0, 6, new Knight(Color.WHITE));
        setPieceAt(0, 7, new Rook(Color.WHITE));
    }

    public void clearBoard() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                squares[r][c] = null;
            }
        }
    }

    public Board copy() {
        return new Board(squares);
    }

    public void copyFrom(Board other) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(other.squares[row], 0, this.squares[row], 0, BOARD_SIZE);
        }
    }

    public static int[] parseSquare(String square) {
        if (square == null || square.length() != 2) {
            throw new IllegalArgumentException("Invalid square: " + square);
        }

        char file = Character.toLowerCase(square.charAt(0));
        char rank = square.charAt(1);
        int col = file - 'a';
        int row = rank - '1';

        if (!isInBounds(row, col)) {
            throw new IllegalArgumentException("Invalid square: " + square);
        }

        return new int[] { row, col };
    }

    public static String toSquare(int row, int col) {
        if (!isInBounds(row, col)) {
            throw new IllegalArgumentException("Square out of bounds: " + row + "," + col);
        }
        return String.valueOf((char) ('a' + col)) + (char) ('1' + row);
    }

    // function to print the board in a human readable format for debugging
    public void printBoard() {
        for (int row = BOARD_SIZE - 1; row >= 0; row--) {
            System.out.print((row + 1) + " ");
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = squares[row][col];
                System.out.print((piece == null ? "." : piece.toBoardSymbol()) + " ");
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h");
    }

    public void printBoardFen() {
        for (int row = BOARD_SIZE - 1; row >= 0; row--) {
            System.out.print((row + 1) + " ");
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = squares[row][col];
                System.out.print((piece == null ? "." : piece.toFenSymbol()) + " ");
            }
            System.out.println();
        }

        System.out.println("  a b c d e f g h");
    }

    private static boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    private static Piece createPromotionPiece(char promotion, Color color) {
        return switch (promotion) {
            case 'n' -> new Knight(color);
            case 'b' -> new Bishop(color);
            case 'r' -> new Rook(color);
            case 'q' -> new Queen(color);
            default -> throw new IllegalArgumentException("Invalid promotion piece: " + promotion);
        };
    }
}
