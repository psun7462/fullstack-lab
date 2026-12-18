package com.lab.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Repository：只写接口，Spring Data 按方法名自动生成 SQL */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username); // → SELECT * FROM users WHERE username = ?

    boolean existsByUsername(String username);
}
