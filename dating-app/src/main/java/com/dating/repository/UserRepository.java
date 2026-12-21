package com.dating.repository;

import com.dating.entity.User;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** Used at registration so "Bob" and "bob" cannot both exist. */
    boolean existsByUsernameIgnoreCase(String username);

    /** Used at registration so "A@x.com" and "a@x.com" cannot both exist. */
    boolean existsByEmailIgnoreCase(String email);

    default User findByUsernameOrThrow(String username) {
        return findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    default User findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}
