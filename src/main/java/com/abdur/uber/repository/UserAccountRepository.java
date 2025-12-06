package com.abdur.uber.repository;

import com.abdur.uber.entity.UserAccount;
import com.abdur.uber.enums.AccountRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAccountRepository extends MongoRepository<UserAccount, String> {

    Optional<UserAccount> findByEmailAddress(String emailAddress);

    boolean existsByEmailAddress(String emailAddress);

    List<UserAccount> findByAccountRole(AccountRole accountRole);

    List<UserAccount> findByIsActiveTrue();
}
