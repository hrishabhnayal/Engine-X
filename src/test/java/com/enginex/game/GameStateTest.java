package com.enginex.game;

import com.enginex.game.move.Move;
import com.enginex.game.move.MoveType;
import com.enginex.game.pieces.King;
import com.enginex.game.pieces.Pawn;
import com.enginex.game.pieces.Piece;
import com.enginex.game.pieces.Rook;
import com.enginex.game.rules.CheckDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class LegalMoveGenerationTest {
    private GameState gameState;

    @BeforeEach
    void setUp() {
        gameState = GameState.initial();
    }

    @Test
    void legal_moves_from_initial_position() {
        List<Move> legalMoves = gameState.getLegalMoves();

        // From initial position, white should have exactly 20 legal moves (16 pawn
        // moves + 4 knight moves)
        assertThat(legalMoves).hasSize(20);
    }

    @Test
    void legal_moves_only_for_current_player() {
        List<Move> legalMoves = gameState.getLegalMoves();

        // All moves should be for white (current turn from initial position)
        for (Move move : legalMoves) {
            assertThat(gameState.getBoardState().getPieceAt(Board.toSquare(move.getFromRow(), move.getFromCol()))
                    .getColor())
                    .isEqualTo(Color.WHITE);
        }
    }

    @Test
    void legal_moves_respect_board_boundaries() {
        List<Move> legalMoves = gameState.getLegalMoves();

        assertThat(legalMoves).allMatch(m -> m.getFromRow() >= 0 && m.getFromRow() < 8 &&
                m.getFromCol() >= 0 && m.getFromCol() < 8 &&
                m.getToRow() >= 0 && m.getToRow() < 8 &&
                m.getToCol() >= 0 && m.getToCol() < 8);
    }

    @Test
    void legal_moves_exclude_moves_leaving_king_in_check() {
        // Clear board
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getBoardArray()[r][c] = null;
            }
        }

        // Place white king at (4, 4)
        board.getBoardArray()[4][4] = new King(Color.WHITE);

        // Place white pawn at (4, 5) to block the check from rook at (4, 6)
        board.getBoardArray()[4][5] = new Pawn(Color.WHITE);

        // Place black rook at (4, 6) attacking king's rank
        board.getBoardArray()[4][6] = new Rook(Color.BLACK);

        List<Move> legalMoves = gameState.getLegalMoves();

        // The pawn at (4, 5) is pinned and cannot move, as it would leave king in
        // check.
        assertThat(legalMoves).noneMatch(m -> m.getFromRow() == 4 && m.getFromCol() == 5);
    }

    @Test
    void legal_moves_exclude_moves_to_friendly_piece() {
        List<Move> legalMoves = gameState.getLegalMoves();

        // No legal move should capture a friendly piece
        for (Move move : legalMoves) {
            Piece targetPiece = gameState.getBoardState().getPieceAt(move.getToRow(), move.getToCol());
            if (targetPiece != null) {
                assertThat(targetPiece.getColor()).isNotEqualTo(Color.WHITE);
            }
        }
    }

    @Test
    void legal_moves_include_captures() {
        // Setup position with captures available
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getBoardArray()[r][c] = null;
            }
        }

        // Place kings so board is valid
        board.getBoardArray()[0][4] = new King(Color.WHITE);
        board.getBoardArray()[7][4] = new King(Color.BLACK);

        // White pawn at (4, 0)
        board.getBoardArray()[4][0] = new Pawn(Color.WHITE);

        // Black pawn at (5, 1)
        board.getBoardArray()[5][1] = new Pawn(Color.BLACK);

        List<Move> legalMoves = gameState.getLegalMoves();

        assertThat(legalMoves)
                .anyMatch(m -> m.getFromRow() == 4 && m.getFromCol() == 0 && m.getToRow() == 5 && m.getToCol() == 1);
    }

    @Test
    void legal_moves_are_unique() {
        List<Move> legalMoves = gameState.getLegalMoves();

        // No duplicate moves should be generated
        assertThat(legalMoves.stream().distinct().count()).isEqualTo(legalMoves.size());
    }

    @Test
    void legal_moves_do_not_include_moves_from_null_squares() {
        List<Move> legalMoves = gameState.getLegalMoves();

        // No move should originate from an empty square
        for (Move move : legalMoves) {
            assertThat(gameState.getBoardState().getPieceAt(Board.toSquare(move.getFromRow(), move.getFromCol())))
                    .isNotNull();
        }
    }

    @Test
    void legal_moves_with_clear_board() {
        // Clear board
        Board board = gameState.getBoardState();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.getBoardArray()[r][c] = null;
            }
        }

        // Place only white king
        board.getBoardArray()[4][4] = new King(Color.WHITE);

        List<Move> legalMoves = gameState.getLegalMoves();

        // King should be able to move in all directions
        assertThat(legalMoves).hasSize(8);
    }

    @Test
    void legal_moves_count_consistency() {
        List<Move> legalMoves1 = gameState.getLegalMoves();
        List<Move> legalMoves2 = gameState.getLegalMoves();

        // Same position should generate same number of moves
        assertThat(legalMoves1).hasSameSizeAs(legalMoves2);
    }

    static class PerftResult {
        long nodes = 0;
        long captures = 0;
        long enPassant = 0;
        long castles = 0;
        long promotions = 0;
        long checks = 0;
        long checkmates = 0;

        void add(PerftResult other) {
            this.nodes += other.nodes;
            this.captures += other.captures;
            this.enPassant += other.enPassant;
            this.castles += other.castles;
            this.promotions += other.promotions;
            this.checks += other.checks;
            this.checkmates += other.checkmates;
        }
    }

    private PerftResult perftDetailed(GameState state, int depth) {
        PerftResult res = new PerftResult();
        if (depth == 0) {
            res.nodes = 1;
            return res;
        }

        List<Move> moves = state.getLegalMoves();
        for (Move move : moves) {
            GameState copy = state.copy();
            copy.applyMove(move);

            if (depth == 1) {
                res.nodes++;
                
                MoveType type = move.getMoveType();
                if (type == MoveType.CAPTURE || type == MoveType.PROMOTION_CAPTURE) {
                    res.captures++;
                } else if (type == MoveType.EN_PASSANT) {
                    res.enPassant++;
                    res.captures++;
                }
                
                if (type == MoveType.KING_SIDE_CASTLE || type == MoveType.QUEEN_SIDE_CASTLE) {
                    res.castles++;
                }
                
                if (type == MoveType.PROMOTION || type == MoveType.PROMOTION_CAPTURE) {
                    res.promotions++;
                }
                
                if (CheckDetector.isKingInCheck(copy.getBoardState(), copy.getCurrentTurn())) {
                    res.checks++;
                }
                
                if (copy.isGameOver() && copy.getTerminationReason() == TerminationReason.CHECKMATE) {
                    res.checkmates++;
                }
            } else {
                res.add(perftDetailed(copy, depth - 1));
            }
        }
        return res;
    }

    @Test
    void perft_depth_1() {
        PerftResult res = perftDetailed(gameState, 1);
        assertThat(res.nodes).isEqualTo(20);
        assertThat(res.captures).isEqualTo(0);
        assertThat(res.enPassant).isEqualTo(0);
        assertThat(res.castles).isEqualTo(0);
        assertThat(res.promotions).isEqualTo(0);
        assertThat(res.checks).isEqualTo(0);
        assertThat(res.checkmates).isEqualTo(0);
    }

    @Test
    void perft_depth_2() {
        PerftResult res = perftDetailed(gameState, 2);
        assertThat(res.nodes).isEqualTo(400);
        assertThat(res.captures).isEqualTo(0);
        assertThat(res.enPassant).isEqualTo(0);
        assertThat(res.castles).isEqualTo(0);
        assertThat(res.promotions).isEqualTo(0);
        assertThat(res.checks).isEqualTo(0);
        assertThat(res.checkmates).isEqualTo(0);
    }

    @Test
    void perft_depth_3() {
        PerftResult res = perftDetailed(gameState, 3);
        assertThat(res.nodes).isEqualTo(8902);
        assertThat(res.captures).isEqualTo(34);
        assertThat(res.enPassant).isEqualTo(0);
        assertThat(res.castles).isEqualTo(0);
        assertThat(res.promotions).isEqualTo(0);
        assertThat(res.checks).isEqualTo(12);
        assertThat(res.checkmates).isEqualTo(0);
    }

    @Test
    void perft_depth_4() {
        PerftResult res = perftDetailed(gameState, 4);
        assertThat(res.nodes).isEqualTo(197281);
        assertThat(res.captures).isEqualTo(1576);
        assertThat(res.enPassant).isEqualTo(0);
        assertThat(res.castles).isEqualTo(0);
        assertThat(res.promotions).isEqualTo(0);
        assertThat(res.checks).isEqualTo(469);
        assertThat(res.checkmates).isEqualTo(8);
    }
}
