package br.com.nb.authorizer.infrastructure.logging;

import java.util.logging.Logger;

public final class LoggerFactory {
    private LoggerFactory() {
    }

    public static Logger getLogger(Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());
        return logger;
    }
}
