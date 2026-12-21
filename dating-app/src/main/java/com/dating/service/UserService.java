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

/** Profile reading and editing, plus the admin-only user management. */
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String USER_ROLE = RoleName.ROLE_USER.name();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final NewsRepository newsRepository;
    private final FileService fileService;

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String username) {
        return UserDto.from(userRepository.findByUsernameOrThrow(username));
    }

    @Transactional
    public UserDto updateUser(String username, UserUpdateRequest request) {
        User user = userRepository.findByUsernameOrThrow(username);
        applyProfileUpdates(user, request);
        return UserDto.from(user);
    }

    // ------------------------------------------------------------- public profiles

    /** Profiles shown in the public feed. Only accounts that have the USER role are listed; admin-only and moderator-only accounts stay invisible. */
    @Transactional(readOnly = true)
    public List<PublicProfileDto> getPublicProfiles() {
        return userRepository.findAll().stream()
                .filter(UserService::isRegularUser)
                .map(PublicProfileDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicProfileDto getPublicProfile(Long id) {
        User user = userRepository.findByIdOrThrow(id);
        if (!isRegularUser(user)) {
            throw new ResourceNotFoundException("Пользователь не найден");
        }
        return PublicProfileDto.from(user);
    }

    // ------------------------------------------------------------------- admin only

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return UserDto.from(userRepository.findByIdOrThrow(id));
    }

    /**
     * Updates a user's profile and, if roles are sent, their roles.
     * An administrator cannot remove the ADMIN role from their own account, and a user
     * must always keep at least one role.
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
     * Deletes a user together with their uploaded files. Their news stay, without an author.
     * An admin may delete anyone except their own account.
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

    // ------------------------------------------------------------------- helpers

    /** True if the account is an ordinary user (has the USER role), as opposed to a staff-only account. */
    private static boolean isRegularUser(User user) {
        return user.roleNames().contains(USER_ROLE);
    }

    /** Copies only the fields that were actually sent (non-null) onto the user. */
    private void applyProfileUpdates(User user, UserUpdateRequest request) {
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getAge() != null) user.setAge(request.getAge());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getCity() != null) user.setCity(request.getCity());
        if (request.getAboutMe() != null) user.setAboutMe(request.getAboutMe());
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(this::parseRoleName)
                .map(roleRepository::findByNameOrThrow)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private RoleName parseRoleName(String name) {
        try {
            return RoleName.valueOf(name);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Неизвестная роль: " + name);
        }
    }
}
