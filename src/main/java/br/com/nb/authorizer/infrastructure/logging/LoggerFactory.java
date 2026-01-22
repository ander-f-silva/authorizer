package br.com.nb.authorizer.infrastructure.logging;

import java.util.logging.Logger;

/**
 * Factory for creating loggers.
 * Centralizes logger creation and configuration.
 */
public final class LoggerFactory {
    private LoggerFactory() {
        // Utility class
    }

    /**
     * Creates a logger for the specified class.
     * 
     * @param clazz The class to create a logger for
     * @return A configured logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());
        // Configure logger if needed (e.g., set level, add handlers)
        return logger;
    }
}
