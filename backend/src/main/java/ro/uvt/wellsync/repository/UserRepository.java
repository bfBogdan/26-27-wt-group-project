package ro.uvt.wellsync.repository;

import org.springframework.data.repository.ListCrudRepository;
import ro.uvt.wellsync.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends ListCrudRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}