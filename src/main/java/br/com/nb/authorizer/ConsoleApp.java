package br.com.nb.authorizer;

import br.com.nb.authorizer.application.OperationsExecutor;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.logging.Logger;

public final class ConsoleApp {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleApp.class);

    public static void main(String[] args) {
        OperationsExecutor operationsExecutor = null;
        
        try {
            logger.info("Starting Authorizer application");
            
            operationsExecutor = ApplicationConfig.createOperationsExecutor();
            
            if (args.length > 0) {
                String filePath = args[0];
                logger.info(() -> String.format("Reading operations from file: %s", filePath));
                processFromFile(filePath, operationsExecutor);
            } else {
                logger.info("Reading operations from stdin");
                processFromStdin(operationsExecutor);
            }
            
            logger.info("Application completed successfully");
            System.exit(0);
            
        } catch (FileNotFoundException e) {
            logger.severe(() -> String.format("File not found: %s", e.getMessage()));
            System.err.println("Error: " + e.getMessage());
            System.err.println("Usage: java -jar authorizer.jar [operations-file]");
            System.err.println("       If no file is provided, reads from stdin");
            System.exit(1);
            
        } catch (IllegalArgumentException e) {
            logger.severe(() -> String.format("Invalid argument: %s", e.getMessage()));
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
            
        } catch (Exception e) {
            logger.severe(() -> String.format("Unexpected error: %s", e.getMessage()));
            logger.severe(() -> {
                StringBuilder sb = new StringBuilder();
                sb.append("Stack trace:\n");
                for (StackTraceElement element : e.getStackTrace()) {
                    sb.append("  ").append(element.toString()).append("\n");
                }
                return sb.toString();
            });
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
            
        } finally {
            if (operationsExecutor != null) {
                logger.info("Shutting down executor");
                operationsExecutor.shutdown();
            }
        }
    }

    private static void processFromStdin(OperationsExecutor executor) {
        Objects.requireNonNull(executor, "OperationsExecutor cannot be null");
        
        try (Scanner scanner = new Scanner(System.in)) {
            int lineNumber = 0;
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                final int currentLineNumber = ++lineNumber;
                
                if (line.isEmpty()) {
                    continue;
                }
                
                try {
                    logger.fine(() -> String.format("Processing line %d: %s", currentLineNumber, 
                        line.length() > 50 ? line.substring(0, 50) + "..." : line));
                    
                    Optional<String> result = executor.executeSingle(line);
                    
                    result.ifPresent(System.out::println);
                    
                } catch (Exception e) {
                    final String errorLine = line;
                    logger.severe(() -> String.format("Error processing line %d: %s - %s", 
                        currentLineNumber, errorLine, e.getMessage()));
                    System.err.println(String.format("{\"error\": \"Failed to process operation: %s\"}", 
                        e.getMessage().replace("\"", "\\\"")));
                }
            }
            
            final int totalLines = lineNumber;
            logger.info(() -> String.format("Processed %d lines from stdin", totalLines));
        }
    }

    private static void processFromFile(String filePath, OperationsExecutor executor) throws FileNotFoundException {
        Objects.requireNonNull(filePath, "File path cannot be null");
        Objects.requireNonNull(executor, "OperationsExecutor cannot be null");
        
        try (Scanner scanner = new Scanner(new FileReader(filePath))) {
            int lineNumber = 0;
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                final int currentLineNumber = ++lineNumber;
                
                if (line.isEmpty()) {
                    continue;
                }
                
                try {
                    logger.fine(() -> String.format("Processing line %d: %s", currentLineNumber, 
                        line.length() > 50 ? line.substring(0, 50) + "..." : line));
                    
                    Optional<String> result = executor.executeSingle(line);
                    
                    result.ifPresent(System.out::println);
                    
                } catch (Exception e) {
                    final String errorLine = line;
                    logger.severe(() -> String.format("Error processing line %d: %s - %s", 
                        currentLineNumber, errorLine, e.getMessage()));
                    System.err.println(String.format("{\"error\": \"Failed to process operation: %s\"}", 
                        e.getMessage().replace("\"", "\\\"")));
                }
            }
            
            final int totalLines = lineNumber;
            logger.info(() -> String.format("Processed %d lines from file", totalLines));
        }
    }
}
