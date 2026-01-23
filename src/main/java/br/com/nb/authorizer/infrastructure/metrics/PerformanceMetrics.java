package br.com.nb.authorizer.infrastructure.metrics;

import java.util.concurrent.atomic.AtomicLong;

public final class PerformanceMetrics {
    private final AtomicLong totalOperations = new AtomicLong(0);
    private final AtomicLong totalExecutionTimeMs = new AtomicLong(0);

    
    public void recordExecution(int operationCount, long executionTimeMs) {
        totalOperations.addAndGet(operationCount);
        totalExecutionTimeMs.addAndGet(executionTimeMs);
    }

    
    public long getTotalOperations() {
        return totalOperations.get();
    }

    
    public long getTotalExecutionTimeMs() {
        return totalExecutionTimeMs.get();
    }

    
    public double getAverageTimePerOperationMs() {
        long totalOps = totalOperations.get();
        if (totalOps == 0) {
            return 0.0;
        }
        return (double) totalExecutionTimeMs.get() / totalOps;
    }

    
    public void reset() {
        totalOperations.set(0);
        totalExecutionTimeMs.set(0);
    }

    @Override
    public String toString() {
        return String.format(
            "PerformanceMetrics{totalOperations=%d, totalTimeMs=%d, avgTimeMs=%.2f}",
            getTotalOperations(),
            getTotalExecutionTimeMs(),
            getAverageTimePerOperationMs()
        );
    }
}
