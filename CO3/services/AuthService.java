package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.User;
import CO1.type.Role;
import CO1.type.UserId;
import CO3.ports.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Application service for customer registration, login, and user management.
 * Depends only on UserRepository port (no CSV coupling).
 */
public final class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = Invariants.requireNonNull(userRepository, "userRepository");
    }

    public User registerCustomer(
        String username,
        String fullName,
        String email,
        String phone,
        String plainPassword
    ) {
        String cleanUsername = Invariants.requireNonBlank(username, "username").toLowerCase();
        String cleanPassword = Invariants.requireNonBlank(plainPassword, "password");
        Invariants.check(cleanPassword.length() >= 4, "Password must be at least 4 characters.");
        Invariants.check(
            userRepository.findByUsername(cleanUsername).isEmpty(),
            "Username '" + cleanUsername + "' is already taken."
        );

        String nextId = generateUserId(userRepository.findAll().size() + 1);
        User customer = new User(
            new UserId(nextId),
            cleanUsername,
            fullName,
            email,
            phone,
            hashPassword(cleanPassword),
            Role.CUSTOMER,
            LocalDateTime.now()
        );
        userRepository.save(customer);
        return customer;
    }

    public User login(String username, String plainPassword) {
        String cleanUsername = Invariants.requireNonBlank(username, "username").toLowerCase();
        String cleanPassword = Invariants.requireNonBlank(plainPassword, "password");
        Optional<User> found = userRepository.findByUsername(cleanUsername);
        if (found.isEmpty()) {
            throw new DomainException("No account found for username: " + cleanUsername);
        }
        User user = found.get();
        if (!user.matchesPasswordHash(hashPassword(cleanPassword))) {
            throw new DomainException("Incorrect password for username: " + cleanUsername);
        }
        return user;
    }

    public Optional<User> findById(UserId userId) {
        return userRepository.findById(userId);
    }

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }

    public static String hashPassword(String plain) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm not available.", ex);
        }
    }

    private String generateUserId(int startSeq) {
        int seq = startSeq;
        while (userRepository.findById(new UserId(String.format("U-%04d", seq))).isPresent()) {
            seq = seq + 1;
        }
        return String.format("U-%04d", seq);
    }
}
