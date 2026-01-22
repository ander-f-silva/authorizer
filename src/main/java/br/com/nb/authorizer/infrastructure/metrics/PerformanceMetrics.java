package br.com.nb.authorizer.infrastructure.metrics;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple performance metrics collector.
 * 
 * <p>This class provides basic metrics for monitoring application performance.
 * In a production system, consider using a proper metrics library like Micrometer
 * or Dropwizard Metrics for more sophisticated monitoring.
 * 
 * <p><strong>Thread Safety:</strong> Uses {@code AtomicLong} for thread-safe
 * counter operations, making it safe for concurrent access.
 * 
 * <p><strong>Metrics Collected:</strong>
 * <ul>
 *   <li>Total operations processed</li>
 *   <li>Total execution time</li>
 *   <li>Average execution time per operation</li>
 * </ul>
 */
public final class PerformanceMetrics {
    private final AtomicLong totalOperations = new AtomicLong(0);
    private final AtomicLong totalExecutionTimeMs = new AtomicLong(0);

    /**
     * Records execution of operations.
     * 
     * @param operationCount Number of operations executed
     * @param executionTimeMs Execution time in milliseconds
     */
    public void recordExecution(int operationCount, long executionTimeMs) {
        totalOperations.addAndGet(operationCount);
        totalExecutionTimeMs.addAndGet(executionTimeMs);
    }

    /**
     * Gets the total number of operations processed.
     * 
     * @return Total operations count
     */
    public long getTotalOperations() {
        return totalOperations.get();
    }

    /**
     * Gets the total execution time in milliseconds.
     * 
     * @return Total execution time in ms
     */
    public long getTotalExecutionTimeMs() {
        return totalExecutionTimeMs.get();
    }

    /**
     * Calculates the average execution time per operation.
     * 
     * @return Average time per operation in milliseconds, or 0 if no operations
     */
    public double getAverageTimePerOperationMs() {
        long totalOps = totalOperations.get();
        if (totalOps == 0) {
            return 0.0;
        }
        return (double) totalExecutionTimeMs.get() / totalOps;
    }

    /**
     * Resets all metrics to zero.
     */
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
