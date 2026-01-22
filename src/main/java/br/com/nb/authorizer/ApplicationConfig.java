package br.com.nb.authorizer;

import br.com.nb.authorizer.application.OperationsExecutor;
import br.com.nb.authorizer.application.handler.OperationHandlerFactory;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;
import br.com.nb.authorizer.infrastructure.persistence.InMemoryAccountRepository;

import java.util.logging.Logger;

/**
 * Application configuration and dependency injection container.
 * 
 * <p>This class follows the Dependency Injection pattern by centralizing the creation
 * and wiring of all application dependencies. It implements the Factory pattern to
 * provide configured instances of key components.
 * 
 * <p><strong>Clean Architecture:</strong> This configuration layer sits at the boundary
 * between the presentation layer and the application layer, creating dependencies in
 * the correct order:
 * <ol>
 *   <li>Infrastructure dependencies (repositories)</li>
 *   <li>Domain services (validation chains)</li>
 *   <li>Application services (use cases, handlers)</li>
 *   <li>Orchestration services (executors)</li>
 * </ol>
 * 
 * <p><strong>Dependency Graph:</strong>
 * <pre>
 * OperationsExecutor
 *   └── OperationHandlerFactory
 *       ├── AccountRepository (InMemoryAccountRepository)
 *       └── TransactionValidationChain
 * </pre>
 * 
 * <p><strong>Future Enhancements:</strong> In a production system, consider using
 * a proper DI framework (like Spring, Guice, or CDI) for more sophisticated
 * dependency management, lifecycle management, and configuration externalization.
 */
public final class ApplicationConfig {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);
    
    /**
     * Creates and configures an OperationsExecutor with all required dependencies.
     * 
     * <p>This factory method creates the complete dependency graph:
     * <ul>
     *   <li>Creates an in-memory account repository</li>
     *   <li>Creates a transaction validation chain with all validators</li>
     *   <li>Creates an operation handler factory with all handlers</li>
     *   <li>Creates an operations executor with Virtual Thread support</li>
     * </ul>
     * 
     * <p><strong>Thread Safety:</strong> The created executor uses Virtual Threads
     * (Java 21) for efficient parallel processing. The repository implementation
     * is thread-safe using {@code AtomicReference}.
     * 
     * @return A fully configured OperationsExecutor instance ready to use
     */
    public static OperationsExecutor createOperationsExecutor() {
        logger.info("Creating application dependencies");
        
        // Infrastructure layer: Repository implementation
        AccountRepository accountRepository = new InMemoryAccountRepository();
        logger.fine("Created InMemoryAccountRepository");
        
        // Domain layer: Validation chain
        TransactionValidationChain validationChain = TransactionValidationChain.create();
        logger.fine("Created TransactionValidationChain");
        
        // Application layer: Handler factory
        OperationHandlerFactory handlerFactory = new OperationHandlerFactory(
            accountRepository,
            validationChain
        );
        logger.fine("Created OperationHandlerFactory");
        
        // Application layer: Operations executor
        OperationsExecutor executor = new OperationsExecutor(handlerFactory);
        logger.info("Application dependencies created successfully");
        
        return executor;
    }
}
