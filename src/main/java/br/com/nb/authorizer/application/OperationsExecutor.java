package br.com.nb.authorizer.application;

import br.com.nb.authorizer.application.handler.OperationHandlerFactory;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;
import br.com.nb.authorizer.infrastructure.metrics.PerformanceMetrics;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;
import java.util.stream.IntStream;

public final class OperationsExecutor {
    private static final Logger logger = LoggerFactory.getLogger(OperationsExecutor.class);
    
    private final OperationHandlerFactory operationHandlerFactory;
    private final ExecutorService executorService;
    private final PerformanceMetrics metrics;

    public OperationsExecutor(OperationHandlerFactory operationHandlerFactory) {
        this(operationHandlerFactory, Executors.newVirtualThreadPerTaskExecutor(), new PerformanceMetrics());
    }

    public OperationsExecutor(
            OperationHandlerFactory operationHandlerFactory,
            ExecutorService executorService) {
        this(operationHandlerFactory, executorService, new PerformanceMetrics());
    }

    public OperationsExecutor(
            OperationHandlerFactory operationHandlerFactory,
            ExecutorService executorService,
            PerformanceMetrics metrics) {
        this.operationHandlerFactory = Objects.requireNonNull(operationHandlerFactory, "OperationHandlerFactory cannot be null");
        this.executorService = Objects.requireNonNull(executorService, "ExecutorService cannot be null");
        this.metrics = Objects.requireNonNull(metrics, "PerformanceMetrics cannot be null");
    }

    public Optional<String> executeSingle(String operation) {
        if (operation == null || operation.trim().isEmpty()) {
            logger.fine("Empty operation received");
            return Optional.empty();
        }

        try {
            OperationType operationType = OperationType.from(operation);
            var handler = operationHandlerFactory.getHandler(operationType)
                .orElseThrow(() -> new IllegalArgumentException("No handler for operation type: " + operationType));
            
            String result = handler.execute(operation);
            return Optional.ofNullable(result);
        } catch (Exception e) {
            logger.severe(() -> String.format("Error executing operation: %s - %s", operation, e.getMessage()));
            throw new RuntimeException("Error executing operation: " + operation, e);
        }
    }

    public List<String> execute(List<String> operations) {
        Objects.requireNonNull(operations, "Operations list cannot be null");
        if (operations.isEmpty()) {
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

    public List<String> executeParallel(List<String> operations) {
        Objects.requireNonNull(operations, "Operations list cannot be null");
        if (operations.isEmpty()) {
            logger.fine("No operations to execute in parallel");
            return List.of();
        }

        logger.info(() -> String.format("Executing %d operations in parallel", operations.size()));
        long startTime = System.currentTimeMillis();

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

        List<String> results = futures.stream()
            .map(CompletableFuture::join)
            .toList();

        long duration = System.currentTimeMillis() - startTime;
        metrics.recordExecution(operations.size(), duration);
        logger.info(() -> String.format("Completed %d operations in parallel in %d ms (avg: %.2f ms/op)", 
            operations.size(), duration, metrics.getAverageTimePerOperationMs()));

        return results;
    }

    public PerformanceMetrics getMetrics() {
        return metrics;
    }

    public void shutdown() {
        logger.info(() -> String.format("Shutting down executor service. Final metrics: %s", metrics));
        executorService.shutdown();
    }
}
