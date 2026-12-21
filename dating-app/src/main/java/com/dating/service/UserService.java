package com.dating.service;

import com.dating.dto.AdminUserUpdateRequest;
import com.dating.dto.PublicProfileDto;
import com.dating.dto.UserDto;
import com.dating.dto.UserUpdateRequest;
import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.entity.User;
import com.dating.exception.BadRequestException;
import com.dating.exception.ForbiddenException;
import com.dating.exception.ResourceNotFoundException;
import com.dating.repository.NewsRepository;
import com.dating.repository.RoleRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Сервис пользователей: чтение и редактирование профилей, а также
 * управление пользователями, доступное только администратору.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    /** Имя роли обычного пользователя ({@code ROLE_USER}); по ней определяется видимость в публичной ленте. */
    private static final String USER_ROLE = RoleName.ROLE_USER.name();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final NewsRepository newsRepository;
    private final FileService fileService;

    /**
     * Возвращает профиль текущего (авторизованного) пользователя.
     *
     * @param username имя пользователя из токена
     * @return данные профиля
     * @throws ResourceNotFoundException если пользователь не найден
     */
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String username) {
        return UserDto.from(userRepository.findByUsernameOrThrow(username));
    }

    /**
     * Обновляет собственный профиль пользователя. Меняются только те поля,
     * которые переданы в запросе (не {@code null}).
     *
     * @param username имя пользователя из токена
     * @param request  новые значения полей профиля
     * @return обновлённые данные профиля
     * @throws ResourceNotFoundException если пользователь не найден
     */
    @Transactional
    public UserDto updateUser(String username, UserUpdateRequest request) {
        User user = userRepository.findByUsernameOrThrow(username);
        applyProfileUpdates(user, request);
        return UserDto.from(user);
    }

    // ------------------------------------------------------------- публичные профили

    /**
     * Возвращает профили для публичной ленты. В список попадают только аккаунты с ролью USER;
     * аккаунты, у которых есть только роль администратора или модератора, остаются скрытыми.
     *
     * @return список публичных профилей
     */
    @Transactional(readOnly = true)
    public List<PublicProfileDto> getPublicProfiles() {
        return userRepository.findAll().stream()
                .filter(UserService::isRegularUser)
                .map(PublicProfileDto::from)
                .toList();
    }

    /**
     * Возвращает публичный профиль одного пользователя.
     *
     * @param id идентификатор пользователя
     * @return публичные данные профиля
     * @throws ResourceNotFoundException если пользователя нет или у него нет роли USER
     *                                   (служебные аккаунты считаются «не найденными»)
     */
    @Transactional(readOnly = true)
    public PublicProfileDto getPublicProfile(Long id) {
        User user = userRepository.findByIdOrThrow(id);
        if (!isRegularUser(user)) {
            throw new ResourceNotFoundException("Пользователь не найден");
        }
        return PublicProfileDto.from(user);
    }

    // ------------------------------------------------------------------- только для администратора

    /**
     * Возвращает полные данные всех пользователей (для администратора).
     *
     * @return список всех пользователей
     */
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::from)
                .toList();
    }

    /**
     * Возвращает полные данные пользователя по идентификатору (для администратора).
     *
     * @param id идентификатор пользователя
     * @return данные пользователя
     * @throws ResourceNotFoundException если пользователь не найден
     */
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return UserDto.from(userRepository.findByIdOrThrow(id));
    }

    /**
     * Обновляет профиль пользователя и, если переданы роли, его роли.
     * Администратор не может снять роль ADMIN со своего собственного аккаунта,
     * а у пользователя всегда должна оставаться хотя бы одна роль.
     *
     * @param userId          идентификатор изменяемого пользователя
     * @param request         новые значения полей профиля и (необязательно) набор ролей
     * @param currentUsername имя администратора, выполняющего операцию
     * @return обновлённые данные пользователя
     * @throws ResourceNotFoundException если пользователь или одна из ролей не найдены
     * @throws BadRequestException       если передан пустой набор ролей или неизвестная роль
     * @throws ForbiddenException        если администратор пытается лишить себя роли ADMIN
     */
    @Transactional
    public UserDto adminUpdateUser(Long userId, AdminUserUpdateRequest request, String currentUsername) {
        User user = userRepository.findByIdOrThrow(userId);
        applyProfileUpdates(user, request);

        if (request.getRoles() != null) {
            if (request.getRoles().isEmpty()) {
                throw new BadRequestException("У пользователя должна быть хотя бы одна роль");
            }
            Set<Role> roles = resolveRoles(request.getRoles());

            boolean isSelf = user.getUsername().equals(currentUsername);
            boolean keepsAdmin = roles.stream().anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
            if (isSelf && !keepsAdmin) {
                throw new ForbiddenException("Нельзя снять с себя роль администратора");
            }
            user.setRoles(roles);
        }
        return UserDto.from(user);
    }

    /**
     * Удаляет пользователя вместе с его загруженными файлами. Его новости сохраняются, но остаются без автора.
     * Администратор может удалить любого пользователя, кроме собственного аккаунта.
     *
     * @param userId          идентификатор удаляемого пользователя
     * @param currentUsername имя администратора, выполняющего операцию
     * @throws ResourceNotFoundException если пользователь не найден
     * @throws ForbiddenException        если администратор пытается удалить самого себя
     */
    @Transactional
    public void deleteUser(Long userId, String currentUsername) {
        User target = userRepository.findByIdOrThrow(userId);
        if (target.getUsername().equals(currentUsername)) {
            throw new ForbiddenException("Нельзя удалить собственный аккаунт");
        }

        fileService.deleteAllFilesOf(target);
        newsRepository.clearAuthor(target);
        userRepository.delete(target);
    }

    // ------------------------------------------------------------------- вспомогательные методы

    /**
     * Проверяет, что аккаунт принадлежит обычному пользователю (есть роль USER),
     * а не является чисто служебным.
     *
     * @param user проверяемый пользователь
     * @return {@code true}, если у пользователя есть роль USER
     */
    private static boolean isRegularUser(User user) {
        return user.roleNames().contains(USER_ROLE);
    }

    /**
     * Переносит на пользователя только те поля, которые действительно были переданы (не {@code null}).
     *
     * @param user    изменяемый пользователь
     * @param request запрос с новыми значениями полей
     */
    private void applyProfileUpdates(User user, UserUpdateRequest request) {
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getAge() != null) user.setAge(request.getAge());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getCity() != null) user.setCity(request.getCity());
        if (request.getAboutMe() != null) user.setAboutMe(request.getAboutMe());
    }

    /**
     * Преобразует имена ролей в сущности из базы данных.
     *
     * @param roleNames имена ролей, например {@code ROLE_ADMIN}
     * @return изменяемое множество найденных ролей
     * @throws BadRequestException       если имя роли неизвестно
     * @throws ResourceNotFoundException если роль отсутствует в базе данных
     */
    private Set<Role> resolveRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(this::parseRoleName)
                .map(roleRepository::findByNameOrThrow)
                .collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * Разбирает строку в значение перечисления {@link RoleName}.
     *
     * @param name имя роли
     * @return соответствующее значение перечисления
     * @throws BadRequestException если такой роли не существует
     */
    private RoleName parseRoleName(String name) {
        try {
            return RoleName.valueOf(name);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Неизвестная роль: " + name);
        }
    }
}
