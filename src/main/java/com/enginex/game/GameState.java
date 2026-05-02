package com.enginex.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.enginex.error.InvalidMoveException;

import com.enginex.game.move.Move;
import com.enginex.game.move.MoveClassifier;
import com.enginex.game.move.MoveType;
import com.enginex.game.move.MoveValidator;
import com.enginex.game.parsers.SanParser;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.PieceType;
import com.enginex.game.pieces.Rook;
import com.enginex.game.rules.CastlingRights;
import com.enginex.game.rules.GameFinishedChecks;

public class GameState {
    private static final int BOARD_SIZE = 8;
    private static final String EMPTY_SQUARE = ".";

    private final Board board;
    private int movesWithoutPawnMoveOrCapture = 0;
    private Map<String, Integer> positionHistory;
    private Color currentTurn;
    private CastlingRights castlingRights;
    private String enPassantTargetSquare;

    private boolean gameOver;
    private String statusMessage;

    public GameState() {
        this.board = new Board();
        this.positionHistory = new HashMap<>();
        this.currentTurn = Color.WHITE;
        this.castlingRights = new CastlingRights();
        this.enPassantTargetSquare = null;
        this.gameOver = false;
        this.statusMessage = "Waiting for input";
        this.positionHistory.put(buildPositionKey(currentTurn), 1);
    }

    public static GameState initial() {
        return new GameState();
    }

    public GameState copy() {
        GameState copy = new GameState();
        for (int r = 0; r < BOARD_SIZE; r++) {
            System.arraycopy(this.board.getSquares()[r], 0, copy.board.getSquares()[r], 0, BOARD_SIZE);
        }
        copy.movesWithoutPawnMoveOrCapture = this.movesWithoutPawnMoveOrCapture;
        copy.positionHistory = new HashMap<>(this.positionHistory);
        copy.currentTurn = this.currentTurn;
        copy.castlingRights = this.castlingRights.copy();
        copy.enPassantTargetSquare = this.enPassantTargetSquare;
        copy.gameOver = this.gameOver;
        copy.statusMessage = this.statusMessage;
        return copy;
    }

    public Piece[][] getBoard() {
        return board.getSquares();
    }

    public Board getBoardState() {
        return board;
    }

    public List<Move> getLegalMoves() {
        List<Move> legalMoves = new ArrayList<>();
        if (gameOver) {
            return legalMoves;
        }

        Piece[][] squares = board.getSquares();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece == null || piece.getColor() != currentTurn) {
                    continue;
                }

                addStandardLegalMoves(legalMoves, piece, row, col);

                // since en passant and castling legality depends on the board state, we check them separately after generating standard moves
                if (piece instanceof Pawn) {
                    addEnPassantLegalMoves(legalMoves, row, col);
                } else if (piece.getType() == PieceType.KING) {
                    addCastlingLegalMoves(legalMoves, row, col);
                }
            }
        }

        return legalMoves;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public CastlingRights getCastlingRights() {
        return castlingRights;
    }

    public String getEnPassantTargetSquare() {
        return enPassantTargetSquare;
    }

    public void flipTurn() {
        currentTurn = currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    public void applyMove(String sanMove) {
        if (isTerminalCommand(sanMove)) {
            gameOver = true;
            statusMessage = "Game ended by user command";
            return;
        }

        applyMove(SanParser.parseSanMove(this, sanMove));
    }

    public void applyMove(Move move) {
        if (move == null) {
            throw new InvalidMoveException("Illegal move: null");
        }

        if (updateBoard(move)) {
            flipTurn();
        }
    }

    private boolean updateBoard(Move move) {
        Piece movingPiece = board.getPieceAt(move.getFromRow(), move.getFromCol());
        MoveType moveType = MoveClassifier.classify(board, movingPiece, move);
        move.setMoveType(moveType);

        if (!MoveValidator.isLegal(this, board, move)) {
            throw new InvalidMoveException("Illegal move: " + move.toUci());
        }

        
        Piece capturedPiece = getCapturedPiece(move, move.getMoveType());

        enPassantTargetSquare = null;
        if (movingPiece instanceof Pawn && Math.abs(move.getToRow() - move.getFromRow()) == 2) {
            enPassantTargetSquare = Board.toSquare((move.getFromRow() + move.getToRow()) / 2, move.getFromCol());
        }

        statusMessage = "Applied move " + move.toUci();
        board.applyMove(move);
        updateCastlingRights(move, movingPiece, capturedPiece);
        updateGameState(movingPiece, capturedPiece);

        return true;
    }

    private void updateGameState(Piece movingPiece, Piece capturedPiece) {
        if (!(movingPiece instanceof Pawn) && capturedPiece == null) {
            movesWithoutPawnMoveOrCapture++;
        } else {
            movesWithoutPawnMoveOrCapture = 0;
        }

        if (movesWithoutPawnMoveOrCapture >= 100) { // 50 full moves = 100 half moves
            gameOver = true;
            statusMessage = "Game ended: 50-move rule";
            return;
        }

        Color nextTurn = currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
        String positionKey = buildPositionKey(nextTurn);
        positionHistory.put(positionKey, positionHistory.getOrDefault(positionKey, 0) + 1);
        if (positionHistory.get(positionKey) >= 3) {
            gameOver = true;
            statusMessage = "Game ended: threefold repetition";
            return;
        }

        if (GameFinishedChecks.isInsufficientMaterial(board)) {
            gameOver = true;
            statusMessage = "Game ended: insufficient material";
            return;
        } else if (GameFinishedChecks.isCheckmate(board, currentTurn)) {
            gameOver = true;
            statusMessage = "Game ended: checkmate";
            return;
        } else if (GameFinishedChecks.isStalemate(board, currentTurn)) {
            gameOver = true;
            statusMessage = "Game ended: stalemate";
            return;
        }
    }

    public String getBoardSummary() {
        StringBuilder summary = new StringBuilder();
        for (int rank = 0; rank < BOARD_SIZE; rank++) {
            for (int file = 0; file < BOARD_SIZE; file++) {
                Piece piece = board.getPieceAt(rank, file);
                summary.append(piece == null ? EMPTY_SQUARE : piece.toBoardSymbol());
                if (file < BOARD_SIZE - 1) {
                    summary.append(' ');
                }
            }
            if (rank < BOARD_SIZE - 1) {
                summary.append("\n");
            }
        }
        return summary.toString();
    }

    private String buildPositionKey(Color sideToMove) {
        return board.getPositionHash()
                + "|"
                + sideToMove
                + "|"
                + buildCastlingRightsKey()
                + "|"
                + (enPassantTargetSquare == null ? "-" : enPassantTargetSquare);
    }

    private String buildCastlingRightsKey() {
        StringBuilder rights = new StringBuilder(4);
        if (castlingRights.canCastle(Color.WHITE, true)) {
            rights.append('K');
        }
        if (castlingRights.canCastle(Color.WHITE, false)) {
            rights.append('Q');
        }
        if (castlingRights.canCastle(Color.BLACK, true)) {
            rights.append('k');
        }
        if (castlingRights.canCastle(Color.BLACK, false)) {
            rights.append('q');
        }
        return rights.isEmpty() ? "-" : rights.toString();
    }

    private boolean isTerminalCommand(String input) {
        return "exit".equalsIgnoreCase(input)
                || "quit".equalsIgnoreCase(input)
                || "resign".equalsIgnoreCase(input);
    }

    private void updateCastlingRights(Move move, Piece movingPiece, Piece capturedPiece) {
        if (movingPiece instanceof Rook) {
            if (move.getFromCol() == 0) {
                castlingRights.revokeQueenSide(movingPiece.getColor());
            } else if (move.getFromCol() == BOARD_SIZE - 1) {
                castlingRights.revokeKingSide(movingPiece.getColor());
            }
        } else if (movingPiece != null && movingPiece.getType() == PieceType.KING) {
            castlingRights.revokeAll(movingPiece.getColor());
        }

        if (capturedPiece instanceof Rook) {
            if (move.getToCol() == 0) {
                castlingRights.revokeQueenSide(capturedPiece.getColor());
            } else if (move.getToCol() == BOARD_SIZE - 1) {
                castlingRights.revokeKingSide(capturedPiece.getColor());
            }
        }
    }

    private Piece getCapturedPiece(Move move, MoveType moveType) {
        if (moveType == MoveType.EN_PASSANT) {
            // since the captured pawn is above the target square for en passant, we need to get it from the fromRow and toCol
            return board.getPieceAt(move.getFromRow(), move.getToCol());
        }
        return board.getPieceAt(move.getToRow(), move.getToCol());
    }

    private void addStandardLegalMoves(List<Move> legalMoves, Piece piece, int row, int col) {
        for (Move candidateMove : piece.generatePseudoLegalMoves(board, row, col)) {
            if (piece instanceof Pawn && isPromotionRank(piece, candidateMove.getToRow())) {
                for (char promotionPiece : new char[] {'q', 'r', 'b', 'n'}) {
                    addIfLegal(legalMoves, new Move(row, col, candidateMove.getToRow(), candidateMove.getToCol(), promotionPiece));
                }
                continue;
            }

            addIfLegal(legalMoves, candidateMove);
        }
    }

    private void addEnPassantLegalMoves(List<Move> legalMoves, int row, int col) {
        if (enPassantTargetSquare == null) {
            return;
        }

        int[] target = Board.parseSquare(enPassantTargetSquare);
        int direction = currentTurn == Color.WHITE ? 1 : -1;
        if (target[0] - row != direction || Math.abs(target[1] - col) != 1) {
            return;
        }

        addIfLegal(legalMoves, new Move(row, col, target[0], target[1]));
    }

    private void addCastlingLegalMoves(List<Move> legalMoves, int row, int col) {
        int homeRow = currentTurn == Color.WHITE ? 0 : BOARD_SIZE - 1;
        if (row != homeRow || col != 4) {
            return;
        }

        addIfLegal(legalMoves, new Move(row, col, row, col + 2));
        addIfLegal(legalMoves, new Move(row, col, row, col - 2));
    }

    private void addIfLegal(List<Move> legalMoves, Move move) {
        Piece piece = board.getPieceAt(move.getFromRow(), move.getFromCol());
        if (piece == null) {
            return;
        }

        move.setMoveType(MoveClassifier.classify(board, piece, move));
        if (MoveValidator.isLegal(this, board, move)) {
            legalMoves.add(move);
        }
    }

    private boolean isPromotionRank(Piece piece, int row) {
        return piece.getType() == PieceType.PAWN
                && row == (piece.getColor() == Color.WHITE ? BOARD_SIZE - 1 : 0);
    }
}
