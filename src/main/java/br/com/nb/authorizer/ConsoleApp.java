package br.com.nb.authorizer;

import br.com.nb.authorizer.application.OperationsExecutor;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Main application entry point for the Authorizer system.
 * 
 * <p>This console application reads operations from a file and processes them
 * sequentially, outputting results to standard output.
 * 
 * <p><strong>Usage:</strong>
 * <pre>
 * java -jar authorizer-1.0-SNAPSHOT.jar operations-file.txt
 * </pre>
 * 
 * <p><strong>Input Format:</strong> Each line should contain a JSON operation:
 * <ul>
 *   <li>Account creation: {@code {"account": {"activeCard": true, "availableLimit": 100}}}</li>
 *   <li>Transaction authorization: {@code {"transaction": {"merchant": "Store", "amount": 50, "time": "2019-02-13T10:00:00.000Z"}}}</li>
 * </ul>
 * 
 * <p><strong>Stream Usage:</strong> Uses streams for reading and filtering file lines,
 * demonstrating functional programming style for I/O operations.
 * 
 * <p><strong>Error Handling:</strong> Implements comprehensive error handling with
 * logging and proper resource cleanup.
 */
public final class ConsoleApp {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleApp.class);
    private static final String MESSAGE_FILE_NOT_FOUND = "File not found.";

    /**
     * Main entry point of the application.
     * 
     * <p>This method:
     * <ol>
     *   <li>Validates command-line arguments</li>
     *   <li>Reads operations from the specified file</li>
     *   <li>Executes operations sequentially</li>
     *   <li>Outputs results to standard output</li>
     *   <li>Handles errors gracefully with logging</li>
     * </ol>
     * 
     * @param args Command-line arguments. First argument should be the path to the operations file.
     */
    public static void main(String[] args) {
        OperationsExecutor operationsExecutor = null;
        
        try {
            logger.info("Starting Authorizer application");
            
            validateArguments(args);
            String fileOperations = args[0];
            
            logger.info(() -> String.format("Reading operations from file: %s", fileOperations));
            List<String> operations = readOperationsFromFile(fileOperations);
            
            if (operations.isEmpty()) {
                logger.warning("No operations found in file");
                System.out.println("No operations to process.");
                System.exit(0);
            }
            
            logger.info(() -> String.format("Processing %d operations", operations.size()));
            operationsExecutor = ApplicationConfig.createOperationsExecutor();
            
            List<String> results = operationsExecutor.execute(operations);
            
            logger.info(() -> String.format("Writing %d results to output", results.size()));
            results.forEach(System.out::println);
            
            logger.info("Application completed successfully");
            System.exit(0);
            
        } catch (FileNotFoundException e) {
            logger.severe(() -> String.format("File not found: %s", e.getMessage()));
            System.err.println("Error: " + e.getMessage());
            System.err.println("Usage: java -jar authorizer.jar <operations-file>");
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

    /**
     * Validates that command-line arguments were provided.
     * 
     * @param args Command-line arguments
     * @throws FileNotFoundException if no arguments provided
     */
    private static void validateArguments(String[] args) throws FileNotFoundException {
        if (args.length == 0) {
            throw new FileNotFoundException(MESSAGE_FILE_NOT_FOUND);
        }
    }

    /**
     * Reads operations from a file, filtering out empty lines.
     * 
     * <p><strong>Stream Usage:</strong> Uses streams to read lines, filter empty ones,
     * and collect into a list. This functional approach is more concise and readable
     * than traditional loops.
     * 
     * <p><strong>Resource Management:</strong> Uses try-with-resources to ensure
     * the Scanner is properly closed even if an exception occurs.
     * 
     * @param filePath Path to the file containing operations
     * @return List of operation JSON strings (non-empty lines)
     * @throws FileNotFoundException if the file doesn't exist
     */
    private static List<String> readOperationsFromFile(String filePath) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new FileReader(filePath))) {
            return scanner.useDelimiter("\n")
                .tokens()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
        }
    }
}
