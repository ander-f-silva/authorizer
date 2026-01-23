package br.com.nb.authorizer.domain.repository;

import br.com.nb.authorizer.domain.Account;

import java.util.Optional;

public interface AccountRepository {
    
    Account save(Account account);

    
    boolean exists();

    
    Optional<Account> find();
}
