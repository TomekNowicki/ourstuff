package pollub.labs.ourstuff.repository;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.ItemStatus;
import pollub.labs.ourstuff.domain.User;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Item> findById(Long id);

    @EntityGraph(attributePaths = {"owner"})
    Page<Item> findAllByOwnerNot(User owner, Pageable pageable);

    Page<Item> findAllByOwnerAndStatusIn(
        User owner,
        Set<ItemStatus> selectedStatuses,
        Pageable pageable
    );

    long countByOwner(User owner);

    long countByOwnerAndStatusIn(
        User owner,
        Collection<ItemStatus> statuses
    );

    default long countActiveItemsBy(User user) {
        return countByOwnerAndStatusIn(
            user,
            Arrays.asList(ItemStatus.getActiveItemStatuses())
        );
    }

    long countByOwnerNot(User owner);
}