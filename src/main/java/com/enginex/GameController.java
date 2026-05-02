package com.enginex;

import com.enginex.dto.MoveResponse;
import com.enginex.error.InvalidMoveException;
import com.enginex.game.GameState;
import com.enginex.game.move.Move;
import com.enginex.search.EngineSearchService;
import com.enginex.search.SearchResult;

public class GameController {
    private final GameState gameState;
    private final EngineSearchService engineSearchService = new EngineSearchService();

    public GameController() {
        this.gameState = GameState.initial();
    }

    public void printBoard() {
        gameState.getBoardState().printBoard();
    }


    public MoveResponse process(String sanMove) {
        try {
            gameState.applyMove(sanMove);
        } catch (InvalidMoveException e) {
            return new MoveResponse(null, false, e.getMessage(), 0);
        }
        printBoard();

        if (gameState.isGameOver()) {
            return new MoveResponse(
                    null,
                    true,
                    gameState.getStatusMessage(),
                    0
            );
        }

        SearchResult searchResult = engineSearchService.findBestMove(gameState);
        Move engineMove = searchResult.getBestMove();
        String engineMoveUci = engineMove == null ? null : engineMove.toUci();
        if (engineMove != null) {
            gameState.applyMove(engineMove);
        }

        return new MoveResponse(
                engineMoveUci,
                gameState.isGameOver(),
                gameState.getStatusMessage(),
                searchResult.getEvaluation()
        );
    }

}

