package com.dating.repository;

import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Репозиторий ролей пользователей ({@link Role}). */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Находит роль по её имени.
     *
     * @param name имя роли
     * @return роль или пустой {@link Optional}, если такой нет
     */
    Optional<Role> findByName(RoleName name);

    /**
     * Проверяет, существует ли роль с указанным именем.
     *
     * @param name имя роли
     * @return {@code true}, если роль есть в базе данных
     */
    boolean existsByName(RoleName name);

    /**
     * Находит роль по имени либо выбрасывает исключение.
     *
     * @param name имя роли
     * @return найденная роль
     * @throws ResourceNotFoundException если роль не найдена
     */
    default Role findByNameOrThrow(RoleName name) {
        return findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена: " + name));
    }
}
