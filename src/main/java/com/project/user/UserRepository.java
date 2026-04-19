package com.project.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// repository interface for User entity with custom queries
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByLoginIgnoreCase(String login);
    Optional<User> findByEmailIgnoreCase(String email);
    default Optional<User> findByLoginOrEmail(String v) {
        return findByLoginIgnoreCase(v).or(() -> findByEmailIgnoreCase(v));
    }
    boolean existsByLoginIgnoreCase(String login);
    boolean existsByEmailIgnoreCase(String email);
    long countByRole(Role role);
}
