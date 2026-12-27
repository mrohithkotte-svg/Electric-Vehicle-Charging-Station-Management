package CO1.models;

import CO1.conditions.Invariants;
import CO1.type.Role;
import CO1.type.UserId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a Customer or Admin account.
 *
 * Identity rule: Two User instances are equal if and only if they share the same UserId.
 * No public setters exist; state is validated at construction.
 */
public final class User {

    private final UserId id;
    private final String username;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String passwordHash;
    private final Role role;
    private final LocalDateTime createdAt;

    public User(
        UserId id,
        String username,
        String fullName,
        String email,
        String phone,
        String passwordHash,
        Role role,
        LocalDateTime createdAt
    ) {
        this.id = Invariants.requireNonNull(id, "User.id");
        this.username = Invariants.requireNonBlank(username, "User.username").toLowerCase();
        this.fullName = Invariants.requireNonBlank(fullName, "User.fullName");
        this.email = Invariants.requireNonBlank(email, "User.email").toLowerCase();
        this.phone = Invariants.requireNonBlank(phone, "User.phone");
        this.passwordHash = Invariants.requireNonBlank(passwordHash, "User.passwordHash");
        this.role = Invariants.requireNonNull(role, "User.role");
        this.createdAt = Invariants.requireNonNull(createdAt, "User.createdAt");
        Invariants.check(this.email.contains("@"), "User.email must contain '@'.");
        Invariants.check(this.phone.length() >= 7, "User.phone must contain at least 7 characters.");
    }

    public UserId id() {
        return id;
    }

    public String username() {
        return username;
    }

    public String fullName() {
        return fullName;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Role role() {
        return role;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    /** Tell, don't ask: verifies a pre-hashed password inside the entity. */
    public boolean matchesPasswordHash(String candidateHash) {
        if (candidateHash == null || candidateHash.isBlank()) {
            return false;
        }
        return this.passwordHash.equals(candidateHash);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof User other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
