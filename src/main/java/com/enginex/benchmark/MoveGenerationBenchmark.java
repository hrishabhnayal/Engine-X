package com.enginex.benchmark;

import com.enginex.game.GameState;
import com.enginex.game.move.Move;

import java.util.List;
import java.util.Locale;


// generally it is not a good idea to benchmark move generation
// since for optimised move generation, the total time taken is very little compared to actually evaluating the position
// but still this is a good proxy for future versions of the engine to see how fast they get and how much it affects the overall performance of the engine
public final class MoveGenerationBenchmark {
    private static final int MAX_DEPTH = 4;
    private static final int WARMUP_RUNS = 100;
    private static final int MEASURED_RUNS = 3;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private MoveGenerationBenchmark() {
    }

    public static void main(String[] args) {
        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            BenchmarkSummary result = benchmarkAverage(depth);
            System.out.printf(
                    Locale.US,
                    "perft(%d): %,d nodes avg %.5f s (%,.0f nodes/s) over %d runs after %d warmup%n",
                    depth,
                    result.nodes(),
                    result.averageElapsedSeconds(),
                    result.averageNodesPerSecond(),
                    result.measuredRuns(),
                    result.warmupRuns());
        }
    }

    static BenchmarkResult benchmark(int depth) {
        GameState state = GameState.initial();
        long startedAt = System.nanoTime();
        long nodes = perft(state, depth);
        long elapsedNanos = System.nanoTime() - startedAt;
        return new BenchmarkResult(depth, nodes, elapsedNanos);
    }

    static BenchmarkSummary benchmarkAverage(int depth) {
        for (int run = 0; run < WARMUP_RUNS; run++) {
            benchmark(depth);
        }

        long nodes = 0L;
        long totalElapsedNanos = 0L;
        for (int run = 0; run < MEASURED_RUNS; run++) {
            BenchmarkResult result = benchmark(depth);
            nodes = result.nodes();
            totalElapsedNanos += result.elapsedNanos();
        }

        return new BenchmarkSummary(depth, nodes, totalElapsedNanos, WARMUP_RUNS, MEASURED_RUNS);
    }

    static long perft(GameState state, int depth) {
        if (depth == 0) {
            return 1L;
        }

        long nodes = 0L;
        List<Move> moves = state.getLegalMoves();
        for (Move move : moves) {
            GameState copy = state.copy();
            copy.applyMove(move);
            nodes += perft(copy, depth - 1);
        }
        return nodes;
    }

    record BenchmarkResult(int depth, long nodes, long elapsedNanos) {
        double elapsedSeconds() {
            return elapsedNanos / NANOS_PER_SECOND;
        }

        double nodesPerSecond() {
            return nodes * NANOS_PER_SECOND / Math.max(1L, elapsedNanos);
        }
    }

    record BenchmarkSummary(int depth, long nodes, long totalElapsedNanos, int warmupRuns, int measuredRuns) {
        double averageElapsedSeconds() {
            return averageElapsedNanos() / NANOS_PER_SECOND;
        }

        double averageNodesPerSecond() {
            return nodes * NANOS_PER_SECOND / Math.max(1L, averageElapsedNanos());
        }

        private long averageElapsedNanos() {
            return totalElapsedNanos / Math.max(1, measuredRuns);
        }
    }
}
