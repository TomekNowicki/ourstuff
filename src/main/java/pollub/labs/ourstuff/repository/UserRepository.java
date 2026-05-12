package pollub.labs.ourstuff.repository;

import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findById(Long id);

    Optional<User> findByNameIgnoreCase(String name);

    Page<User> findAllByRoleNot(UserRole role, Pageable pageable);

    long countByRoleNot(UserRole role);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCaseAndNameNot(String email, String name);

    boolean existsByPhoneAndNameNot(String phone, String name);
}