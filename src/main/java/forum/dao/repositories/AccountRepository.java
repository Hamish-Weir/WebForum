package forum.dao.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import forum.dao.entities.Account;

public interface AccountRepository extends CrudRepository<Account, Long> {

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    Optional<Account> findByUsernameIgnoreCase(String username);
    Optional<Account> findByEmailIgnoreCase(String email);
}