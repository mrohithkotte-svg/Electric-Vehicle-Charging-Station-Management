package CO3.ports;

import CO1.models.User;
import CO1.type.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for User persistence.
 * CO3 Dependency Inversion: CSV infrastructure implements this port and depends inward.
 */
public interface UserRepository {
    void save(User user);
    Optional<User> findById(UserId id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
}
