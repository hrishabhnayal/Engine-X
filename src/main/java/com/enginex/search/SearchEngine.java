package com.enginex.search;

import com.enginex.game.GameState;

public interface SearchEngine {

    //TODO: add cache management to avoid re-evaluating positions we've already seen in the search tree
    
    //WARNING: manage memory carefully, as the tree can grow exponentially
    int evaluatePosition(GameState gameState, int depth);

}
