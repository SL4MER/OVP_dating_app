package com.dating.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Пользователь приложения знакомств: учётные данные, анкета и роли (таблица {@code users}). */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /** Уникальный идентификатор пользователя. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Логин; уникален. */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /** Хэш пароля (открытый пароль не хранится). */
    @Column(nullable = false)
    private String password;

    /** Адрес электронной почты; уникален. */
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    /** Имя. */
    @Column(length = 100)
    private String firstName;

    /** Фамилия. */
    @Column(length = 100)
    private String lastName;

    /** Возраст. */
    private Integer age;

    /** Пол. */
    @Column(length = 20)
    private String gender;

    /** Город. */
    @Column(length = 100)
    private String city;

    /** Текст «О себе». */
    @Column(columnDefinition = "TEXT")
    private String aboutMe;

    /** URL-путь к файлу аватара; может отсутствовать. */
    @Column(length = 500)
    private String avatarPath;

    /** Сколько раз пользователь входил в систему. */
    @Column(nullable = false)
    @Builder.Default
    private Integer visitCount = 0;

    /**
     * Время последнего входа ({@code lastVisit}) и время регистрации ({@code createdAt});
     * при первом сохранении оба задаются автоматически.
     */
    private LocalDateTime lastVisit;
    private LocalDateTime createdAt;

    /**
     * Роли пользователя. Связь многие-ко-многим через таблицу {@code user_roles}
     * (владелец связи — пользователь), загружается сразу; каскадных операций нет.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /** Перед первым сохранением выставляет время регистрации и последнего визита. */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastVisit = LocalDateTime.now();
    }

    /** Учитывает очередной вход: увеличивает счётчик посещений и обновляет время последнего визита. */
    public void incrementVisitCount() {
        this.visitCount++;
        this.lastVisit = LocalDateTime.now();
    }

    /**
     * Возвращает имена ролей пользователя, например {@code ROLE_USER},
     * в отсортированном виде, чтобы результат был стабильным.
     *
     * @return отсортированное множество имён ролей
     */
    public Set<String> roleNames() {
        return roles.stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toCollection(TreeSet::new));
    }
}
