package com.dating.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 100)
    private String firstName;

    @Column(length = 100)
    private String lastName;

    private Integer age;

    @Column(length = 20)
    private String gender;

    @Column(length = 100)
    private String city;

    @Column(columnDefinition = "TEXT")
    private String aboutMe;

    @Column(length = 500)
    private String avatarPath;

    @Column(nullable = false)
    @Builder.Default
    private Integer visitCount = 0;

    private LocalDateTime lastVisit;
    private LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastVisit = LocalDateTime.now();
    }

    public void incrementVisitCount() {
        this.visitCount++;
        this.lastVisit = LocalDateTime.now();
    }

    /** Role names such as {@code ROLE_USER}, sorted so the output is stable. */
    public Set<String> roleNames() {
        return roles.stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toCollection(TreeSet::new));
    }
}
