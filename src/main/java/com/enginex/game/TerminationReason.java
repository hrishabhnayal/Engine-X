package com.enginex.game;

public enum TerminationReason {
    NONE,
    CHECKMATE,
    STALEMATE,
    FIFTY_MOVE_RULE,
    THREEFOLD_REPETITION,
    INSUFFICIENT_MATERIAL,
    USER_TERMINATED
}
