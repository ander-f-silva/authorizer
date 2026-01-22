package br.com.nb.authorizer.application;

import br.com.nb.authorizer.application.handler.OperationHandlerFactory;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;
import br.com.nb.authorizer.infrastructure.metrics.PerformanceMetrics;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;
import java.util.stream.IntStream;

/**
 * Executor for operations with parallel processing support.
 * 
 * <p>This class provides two execution modes:
 * <ul>
 *   <li><strong>Sequential:</strong> Executes operations one by one, maintaining order</li>
 *   <li><strong>Parallel:</strong> Executes operations concurrently using Virtual Threads (Java 21)</li>
 * </ul>
 * 
 * <p><strong>Parallelism with Virtual Threads:</strong>
 * Java 21 introduced Virtual Threads (Project Loom), which are lightweight threads
 * managed by the JVM. They allow for massive concurrency with minimal overhead.
 * This executor uses {@code Executors.newVirtualThreadPerTaskExecutor()} to create
 * a virtual thread for each operation, enabling efficient parallel processing.
 * 
 * <p><strong>When to Use Parallel Execution:</strong>
 * <ul>
 *   <li>Large batches of independent operations</li>
 *   <li>Operations that involve I/O or external calls</li>
 *   <li>When order preservation is important (parallel execution maintains order)</li>
 * </ul>
 * 
 * <p><strong>Stream Usage:</strong> Both execution methods use streams for
 * functional-style processing, which is more readable and maintainable.
 * 
 * @see ExecutorService
 * @see CompletableFuture
 */
public final class OperationsExecutor {
    private static final Logger logger = LoggerFactory.getLogger(OperationsExecutor.class);
    
    private final OperationHandlerFactory operationHandlerFactory;
    private final ExecutorService executorService;
    private final PerformanceMetrics metrics;

    /**
     * Creates an executor with default Virtual Thread executor service and metrics.
     */
    public OperationsExecutor(OperationHandlerFactory operationHandlerFactory) {
        this(operationHandlerFactory, Executors.newVirtualThreadPerTaskExecutor(), new PerformanceMetrics());
    }

    /**
     * Creates an executor with a custom executor service and metrics.
     */
    public OperationsExecutor(
            OperationHandlerFactory operationHandlerFactory,
            ExecutorService executorService) {
        this(operationHandlerFactory, executorService, new PerformanceMetrics());
    }

    /**
     * Creates an executor with custom executor service and metrics.
     */
    public OperationsExecutor(
            OperationHandlerFactory operationHandlerFactory,
            ExecutorService executorService,
            PerformanceMetrics metrics) {
        if (operationHandlerFactory == null) {
            throw new IllegalArgumentException("OperationHandlerFactory cannot be null");
        }
        if (executorService == null) {
            throw new IllegalArgumentException("ExecutorService cannot be null");
        }
        if (metrics == null) {
            throw new IllegalArgumentException("PerformanceMetrics cannot be null");
        }
        this.operationHandlerFactory = operationHandlerFactory;
        this.executorService = executorService;
        this.metrics = metrics;
    }

    /**
     * Creates an executor with default Virtual Thread executor service.
     * 
     * <p>Virtual Threads are perfect for I/O-bound operations as they allow
     * the JVM to efficiently manage thousands of concurrent operations.
     * 
     * @param operationHandlerFactory Factory for creating operation handlers
     */

    /**
     * Executes operations sequentially (maintaining order).
     * 
     * <p>This method processes operations one by one, ensuring deterministic
     * behavior and easy debugging. Use this method when:
     * <ul>
     *   <li>Operations must be processed in strict order</li>
     *   <li>Operations are CPU-bound and fast</li>
     *   <li>Debugging or tracing is important</li>
     * </ul>
     * 
     * <p><strong>Stream Usage:</strong> Uses streams with map for functional-style
     * processing, making the code more declarative and easier to understand.
     * 
     * @param operations List of JSON operation strings
     * @return List of JSON result strings in the same order as input
     */
    public List<String> execute(List<String> operations) {
        if (operations == null || operations.isEmpty()) {
            logger.fine("No operations to execute");
            return List.of();
        }

        logger.info(() -> String.format("Executing %d operations sequentially", operations.size()));
        long startTime = System.currentTimeMillis();

        List<String> results = operations.stream()
            .map(operation -> {
                try {
                    OperationType operationType = OperationType.from(operation);
                    var handler = operationHandlerFactory.getHandler(operationType)
                        .orElseThrow(() -> new IllegalArgumentException("No handler for operation type: " + operationType));
                    
                    return handler.execute(operation);
                } catch (Exception e) {
                    logger.severe(() -> String.format("Error executing operation: %s - %s", operation, e.getMessage()));
                    throw new RuntimeException("Error executing operation: " + operation, e);
                }
            })
            .toList();

        long duration = System.currentTimeMillis() - startTime;
        metrics.recordExecution(operations.size(), duration);
        logger.info(() -> String.format("Completed %d operations in %d ms (avg: %.2f ms/op)", 
            operations.size(), duration, metrics.getAverageTimePerOperationMs()));

        return results;
    }

    /**
     * Executes operations in parallel while maintaining order.
     * 
     * <p>This method uses {@code CompletableFuture} to process operations concurrently
     * but preserves the order of results. Virtual Threads enable efficient parallel
     * execution even with thousands of operations.
     * 
     * <p><strong>How Order is Preserved:</strong>
     * Operations are submitted to the executor service in order, creating futures
     * in sequence. When collecting results, {@code CompletableFuture.join()} is called
     * in order, ensuring results match input order even though execution is parallel.
     * 
     * <p><strong>Stream Usage:</strong> Uses streams with {@code IntStream} to create
     * futures and then maps them to results, demonstrating advanced stream usage for
     * parallel processing.
     * 
     * <p><strong>Performance Benefits:</strong>
     * Virtual Threads allow this method to handle thousands of concurrent operations
     * efficiently, making it ideal for batch processing scenarios.
     * 
     * @param operations List of JSON operation strings
     * @return List of JSON result strings in the same order as input
     */
    public List<String> executeParallel(List<String> operations) {
        if (operations == null || operations.isEmpty()) {
            logger.fine("No operations to execute in parallel");
            return List.of();
        }

        logger.info(() -> String.format("Executing %d operations in parallel", operations.size()));
        long startTime = System.currentTimeMillis();

        // Create futures for all operations using streams
        List<CompletableFuture<String>> futures = IntStream.range(0, operations.size())
            .mapToObj(index -> {
                String operation = operations.get(index);
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        logger.fine(() -> String.format("Processing operation %d: %s", index, operation.substring(0, Math.min(50, operation.length()))));
                        OperationType operationType = OperationType.from(operation);
                        var handler = operationHandlerFactory.getHandler(operationType)
                            .orElseThrow(() -> new IllegalArgumentException("No handler for operation type: " + operationType));
                        
                        return handler.execute(operation);
                    } catch (Exception e) {
                        logger.severe(() -> String.format("Error executing operation %d: %s - %s", index, operation, e.getMessage()));
                        throw new RuntimeException("Error executing operation: " + operation, e);
                    }
                }, executorService);
            })
            .toList();

        // Wait for all futures and collect results in order
        // Using streams to map futures to results maintains order
        List<String> results = futures.stream()
            .map(CompletableFuture::join)
            .toList();

        long duration = System.currentTimeMillis() - startTime;
        metrics.recordExecution(operations.size(), duration);
        logger.info(() -> String.format("Completed %d operations in parallel in %d ms (avg: %.2f ms/op)", 
            operations.size(), duration, metrics.getAverageTimePerOperationMs()));

        return results;
    }

    /**
     * Gets the performance metrics for this executor.
     * 
     * @return Performance metrics instance
     */
    public PerformanceMetrics getMetrics() {
        return metrics;
    }

    /**
     * Shutdown the executor service gracefully.
     * 
     * <p>This method should be called when done using the executor to ensure
     * proper cleanup of resources. After shutdown, the executor cannot accept
     * new tasks.
     * 
     * <p>Before shutting down, logs final performance metrics.
     */
    public void shutdown() {
        logger.info(() -> String.format("Shutting down executor service. Final metrics: %s", metrics));
        executorService.shutdown();
    }
}
