package com.enginex.search;

import com.enginex.game.GameState;

public class MinimaxSearchEngine implements SearchEngine {
    @Override
    public int evaluatePosition(GameState gameState, int depth) {
        //TODO: replace with actual implemetation
        return (int) (Math.random() * 100);
    }
}
