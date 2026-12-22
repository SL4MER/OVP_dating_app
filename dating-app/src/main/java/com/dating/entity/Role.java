package com.dating.entity;

import jakarta.persistence.*;
import lombok.*;

/** Роль пользователя в системе (хранится в таблице {@code roles}). */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    /** Уникальный идентификатор роли. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Имя роли; хранится в базе в виде строки и уникально. */
    @Column(unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    private RoleName name;

    /** Допустимые имена ролей. */
    public enum RoleName {
        /** Обычный пользователь. */
        ROLE_USER,
        /** Модератор. */
        ROLE_MODERATOR,
        /** Администратор. */
        ROLE_ADMIN
    }
}
