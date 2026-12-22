package com.dating.repository;

import com.dating.entity.User;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Репозиторий пользователей ({@link User}). */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Находит пользователя по имени пользователя (с учётом регистра).
     *
     * @param username имя пользователя
     * @return пользователь или пустой {@link Optional}, если такого нет
     */
    Optional<User> findByUsername(String username);

    /**
     * Находит пользователя по адресу электронной почты (с учётом регистра).
     *
     * @param email адрес электронной почты
     * @return пользователь или пустой {@link Optional}, если такого нет
     */
    Optional<User> findByEmail(String email);

    /**
     * Проверяет, занято ли имя пользователя (с учётом регистра).
     *
     * @param username имя пользователя
     * @return {@code true}, если такой пользователь существует
     */
    boolean existsByUsername(String username);

    /**
     * Проверяет, зарегистрирован ли адрес электронной почты (с учётом регистра).
     *
     * @param email адрес электронной почты
     * @return {@code true}, если такой адрес уже есть
     */
    boolean existsByEmail(String email);

    /**
     * Проверяет занятость имени пользователя без учёта регистра.
     * Используется при регистрации, чтобы нельзя было создать и «Bob», и «bob».
     *
     * @param username имя пользователя
     * @return {@code true}, если такое имя уже занято
     */
    boolean existsByUsernameIgnoreCase(String username);

    /**
     * Проверяет, зарегистрирован ли email, без учёта регистра.
     * Используется при регистрации, чтобы нельзя было создать и «A@x.com», и «a@x.com».
     *
     * @param email адрес электронной почты
     * @return {@code true}, если такой email уже есть
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Находит пользователя по имени либо выбрасывает исключение.
     *
     * @param username имя пользователя
     * @return найденный пользователь
     * @throws ResourceNotFoundException если пользователь не найден
     */
    default User findByUsernameOrThrow(String username) {
        return findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    /**
     * Находит пользователя по идентификатору либо выбрасывает исключение.
     *
     * @param id идентификатор пользователя
     * @return найденный пользователь
     * @throws ResourceNotFoundException если пользователь не найден
     */
    default User findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}
