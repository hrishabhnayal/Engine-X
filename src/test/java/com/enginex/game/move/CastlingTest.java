package com.enginex.game.move;

import com.enginex.game.Board;
import com.enginex.game.Color;
import com.enginex.game.GameState;
import com.enginex.game.pieces.Rook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class CastlingTest {
    private GameState gameState;
    private Board board;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
        board = gameState.getBoardState();
    }

    @Test
    void white_kingside_castling_move_available_from_initial_position() {
        // Clear pieces between king and rook
        board.getBoardArray()[0][5] = null;
        board.getBoardArray()[0][6] = null;

        List<Move> legalMoves = gameState.getLegalMoves();

        assertThat(legalMoves)
                .anyMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void white_castling_kingside_after_piece_movement() {
        clearBetweenKingAndRook(Color.WHITE, true);
        // Clear pawn to allow a simple king move
        gameState.applyMove("e4");
        gameState.applyMove("e5"); // Black makes a random move

        // Move king then move back
        gameState.applyMove("Ke2");
        gameState.applyMove("d5"); // Black makes a random move
        gameState.applyMove("Ke1");
        gameState.applyMove("d4"); // Black makes a random move

        List<Move> legalMoves = gameState.getLegalMoves();
        assertThat(legalMoves)
                .noneMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE
                        || m.getMoveType() == MoveType.QUEEN_SIDE_CASTLE);
        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, true)).isFalse();
        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, false)).isFalse();
        // legal moves does not contain i.e e1g1 and e1c1
        assertThat(legalMoves)
                .noneMatch(m -> m.getFromRow() == 0 && m.getFromCol() == 4 && m.getToRow() == 0
                        && (m.getToCol() == 6 || m.getToCol() == 2));
    }

    @Test
    void black_castling_kingside() {
        gameState.flipTurn(); // Set turn to black
        clearBetweenKingAndRook(Color.BLACK, true);

        List<Move> legalMoves = gameState.getLegalMoves();
        assertThat(legalMoves)
                .anyMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void castling_rights_revoked_after_king_move() {
        clearBetweenKingAndRook(Color.WHITE, true);
        board.getBoardArray()[1][4] = null; // clear white pawn at e2
        gameState.applyMove("Ke2"); // move king to e2

        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, true)).isFalse();
        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, false)).isFalse();
    }

    @Test
    void castling_rights_revoked_after_rook_move() {
        clearBetweenKingAndRook(Color.WHITE, true);
        board.getBoardArray()[1][7] = null;
        gameState.applyMove(new Move(0, 7, 1, 7)); // Move kingside rook

        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, true)).isFalse();
        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, false)).isTrue();
    }

    @Test
    void cannot_castle_through_check() {
        clearBetweenKingAndRook(Color.WHITE, true);
        // Black rook at (5, 5)
        board.getBoardArray()[5][5] = new Rook(Color.BLACK);
        // remove pawn at (1, 5) to allow rook to attack through the empty square
        board.getBoardArray()[1][5] = null;

        assertThat(gameState.getLegalMoves())
                .noneMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void cannot_castle_from_check() {
        clearBetweenKingAndRook(Color.WHITE, true);
        // Black rook at (5, 4)
        board.getBoardArray()[5][4] = new Rook(Color.BLACK);
        // remove pawn at (1, 4) to allow rook to attack the king
        board.getBoardArray()[1][4] = null;

        assertThat(gameState.getLegalMoves())
                .noneMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void cannot_castle_into_check() {
        clearBetweenKingAndRook(Color.WHITE, true);
        // Black rook at (5, 6) attacking the square the king would move into
        board.getBoardArray()[5][6] = new Rook(Color.BLACK);
        // remove pawn at (1, 6) to allow rook to attack the square
        board.getBoardArray()[1][6] = null;

        assertThat(gameState.getLegalMoves())
                .noneMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void cannot_castle_if_rook_is_captured() {
        clearBetweenKingAndRook(Color.WHITE, true);
        // Black rook at (1, 7) capturing white rook at (0, 7)
        board.getBoardArray()[1][7] = new Rook(Color.BLACK);

        gameState.flipTurn(); // Switch to black's turn
        gameState.applyMove(new Move(1, 7, 0, 7));

        assertThat(gameState.getCastlingRights().canCastle(Color.WHITE, true)).isFalse();
        assertThat(gameState.getLegalMoves())
                .noneMatch(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE);
    }

    @Test
    void cannot_castle_with_pieces_between() {
        // Pieces must be cleared between king and rook
        List<Move> legalMoves = gameState.getLegalMoves();

        // From initial position, no castling possible due to pieces in the way
        assertThat(legalMoves)
                .filteredOn(m -> m.getMoveType() == MoveType.KING_SIDE_CASTLE)
                .isEmpty();
    }

    private void clearBetweenKingAndRook(Color color, boolean kingSide) {
        int kingRow = color == Color.WHITE ? 0 : 7;
        int[] clearCols = kingSide ? new int[] { 5, 6 } : new int[] { 1, 2, 3 };

        for (int col : clearCols) {
            board.getBoardArray()[kingRow][col] = null;
        }
    }
}
