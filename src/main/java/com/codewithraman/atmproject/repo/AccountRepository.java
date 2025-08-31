package com.codewithraman.atmproject.repo;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.codewithraman.atmproject.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
}