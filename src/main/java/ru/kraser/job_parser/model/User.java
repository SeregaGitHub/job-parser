package ru.kraser.job_parser.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import ru.kraser.job_parser.enums.Role;

import java.time.Instant;
import java.util.UUID;

@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@ToString
@Builder
public class User implements Persistable<UUID> {

    @Id
    private UUID id;

    @Transient
    @Builder.Default
    private boolean newEntity = true;

    private String username;

    @JsonIgnore
    @ToString.Exclude
    private String password;

    @Builder.Default
    private boolean enabled = true;

    private String email;

    private Role role;

    @CreatedDate
    @Column("created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    @Column("last_login_at")
    private Instant lastLoginAt;

    // Spring Data R2DBC будет использовать именно этот конструктор при чтении из БД
    // чтобы было - this.newEntity = false; !!!
    @PersistenceCreator
    public User(UUID id, String username, String password, boolean enabled,
                String email, Role role, Instant createdAt, Instant updatedAt,
                Instant lastLoginAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.enabled = enabled;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastLoginAt = lastLoginAt;
        this.newEntity = false;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
