package forum.dao.services;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import forum.dao.entities.Account;
import forum.dao.repositories.AccountRepository;
import forum.exceptions.DuplicateEmailException;
import forum.exceptions.DuplicateResourceException;
import forum.exceptions.DuplicateUsernameException;
import forum.exceptions.InvalidEmailException;
import forum.exceptions.InvalidPasswordException;
import forum.exceptions.InvalidUsernameException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AccountService implements UserDetailsService{

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Account loadUserByUsername(String username) throws UsernameNotFoundException {

        Account acc = accountRepository.findByUsernameIgnoreCase(username).orElseThrow(() -> new
                UsernameNotFoundException("User details not found for the user: " + username));
        return acc;
    }

    public Account findById(Long userID) {
        Account acc = accountRepository.findById(userID).orElseThrow(() -> new 
            UsernameNotFoundException("User details not found for the user: " + userID));
        return acc;
    }

    public Account makeAdmin(Long userID) {

        Account acc = accountRepository.findById(userID).orElseThrow(() -> new 
            UsernameNotFoundException("User details not found for the user: " + userID));
        acc.setRole("ROLE_ADMIN");

        return acc;
    }

    public Account newUser(String username, String email, String pwd) throws InvalidUsernameException, InvalidEmailException, InvalidPasswordException, DuplicateUsernameException, DuplicateEmailException {
        
        if (username == null || username.isBlank()) {
            throw new InvalidUsernameException("Invalid Username: " + username);
        }
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new InvalidEmailException("Invalid Email Address: " + email);
        }
        if (pwd == null || pwd.isBlank()) {
            throw new InvalidPasswordException("Invalid Password: " + pwd);
        }

        if (accountRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateUsernameException("Duplicate Username: " + username);
        }
        if (accountRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("Duplicate Email: " + email);
        }

        String hashedPassword = passwordEncoder.encode(pwd);


        Account user = new Account();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(hashedPassword);
        user.setRole("ROLE_USER");

        try {
            return accountRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Race condition guard: two requests passed the pre-check simultaneously
            throw new DuplicateResourceException("User could not be created due to a conflict");
        }
    }
}
