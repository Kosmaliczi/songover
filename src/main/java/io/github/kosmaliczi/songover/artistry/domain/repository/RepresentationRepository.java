package io.github.kosmaliczi.songover.artistry.domain.repository;

import io.github.kosmaliczi.songover.artistry.domain.model.Representation;
import io.github.kosmaliczi.songover.artistry.domain.model.RepresentationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface RepresentationRepository extends JpaRepository<Representation, UUID> {

    Page<Representation> findAllByManagerAccountId(UUID managerAccountId, Pageable pageable);

    Page<Representation> findAllByManagerAccountIdAndStatus(UUID managerAccountId, RepresentationStatus status,
                                                            Pageable pageable);

    Page<Representation> findAllByArtistId(UUID artistId, Pageable pageable);

    Page<Representation> findAllByArtistIdAndStatus(UUID artistId, RepresentationStatus status, Pageable pageable);

    boolean existsByArtistIdAndManagerAccountIdAndStatusIn(UUID artistId, UUID managerAccountId,
                                                           Collection<RepresentationStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Representation> findWithLockById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Representation> findAllWithLockByArtistIdOrderById(UUID artistId);

    @Query("""
            select coalesce(sum(r.revenueSharePercent), 0) from Representation r
            where r.artistId = :artistId and r.status = RepresentationStatus.ACTIVE
            """)
    BigDecimal sumActiveRevenueShare(UUID artistId);

    @Query("""
            select r.artistId from Representation r
            where r.managerAccountId = :accountId and r.status = RepresentationStatus.ACTIVE
            """)
    Set<UUID> findRepresentedArtistIds(UUID accountId);
}
