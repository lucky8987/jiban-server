package com.jiban.server.repository;

import com.jiban.server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    Optional<User> findByApiKey(String apiKey);

    boolean existsByPhone(String phone);
}
