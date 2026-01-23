package br.com.nb.authorizer;

import br.com.nb.authorizer.application.OperationsExecutor;
import br.com.nb.authorizer.application.handler.OperationHandlerFactory;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;
import br.com.nb.authorizer.infrastructure.logging.LoggerFactory;
import br.com.nb.authorizer.infrastructure.persistence.InMemoryAccountRepository;

import java.util.logging.Logger;

public final class ApplicationConfig {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);
    
    public static OperationsExecutor createOperationsExecutor() {
        logger.info("Creating application dependencies");
        
        AccountRepository accountRepository = new InMemoryAccountRepository();
        logger.fine("Created InMemoryAccountRepository");
        
        TransactionValidationChain validationChain = TransactionValidationChain.create();
        logger.fine("Created TransactionValidationChain");
        
        OperationHandlerFactory handlerFactory = new OperationHandlerFactory(
            accountRepository,
            validationChain
        );
        logger.fine("Created OperationHandlerFactory");
        
        OperationsExecutor executor = new OperationsExecutor(handlerFactory);
        logger.info("Application dependencies created successfully");
        
        return executor;
    }
}
