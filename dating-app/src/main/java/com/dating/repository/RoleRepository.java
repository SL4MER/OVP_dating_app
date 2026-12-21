package com.dating.repository;

import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

    boolean existsByName(RoleName name);

    default Role findByNameOrThrow(RoleName name) {
        return findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена: " + name));
    }
}
