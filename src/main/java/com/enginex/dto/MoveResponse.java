package com.enginex.dto;

public class MoveResponse {
    private final String engineMove;
    private final boolean gameOver;
    private final String statusMessage;
    private final int evaluation;

    public MoveResponse(String engineMove, boolean gameOver, String statusMessage, int evaluation) {
        this.engineMove = engineMove;
        this.gameOver = gameOver;
        this.statusMessage = statusMessage;
        this.evaluation = evaluation;
    }

    public String getEngineMove() {
        return engineMove;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public int getEvaluation() {
        return evaluation;
    }

    public String formatForConsole() {
        StringBuilder builder = new StringBuilder();
        if (engineMove != null && !engineMove.isBlank()) {
            builder.append("Engine move: ").append(engineMove).append(System.lineSeparator());
        }
        builder.append("Evaluation: ").append(evaluation).append(System.lineSeparator());
        builder.append("Status: ").append(statusMessage).append(System.lineSeparator());
        return builder.toString();
    }
}
