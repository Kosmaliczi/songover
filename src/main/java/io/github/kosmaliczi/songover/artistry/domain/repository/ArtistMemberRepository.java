package io.github.kosmaliczi.songover.artistry.domain.repository;

import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMember;
import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMemberRole;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ArtistMemberRepository extends JpaRepository<ArtistMember, UUID> {

    boolean existsByArtistIdAndAccountId(UUID artistId, UUID accountId);

    boolean existsByArtistIdAndAccountIdAndRole(UUID artistId, UUID accountId, ArtistMemberRole role);

    boolean existsByArtistIdAndRole(UUID artistId, ArtistMemberRole role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<ArtistMember> findAllWithLockByArtistIdAndRoleOrderById(UUID artistId, ArtistMemberRole role);

    @Query("select m.artistId from ArtistMember m where m.accountId = :accountId")
    Set<UUID> findArtistIdsByAccountId(UUID accountId);

    void deleteAllByArtistId(UUID artistId);
}
