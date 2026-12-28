package io.github.kosmaliczi.songover.artistry.application;

import io.github.kosmaliczi.songover.artistry.access.ArtistMembership;
import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMember;
import io.github.kosmaliczi.songover.artistry.domain.model.ArtistMemberRole;
import io.github.kosmaliczi.songover.artistry.domain.model.Representation;
import io.github.kosmaliczi.songover.artistry.domain.repository.ArtistMemberRepository;
import io.github.kosmaliczi.songover.artistry.domain.repository.RepresentationRepository;
import io.github.kosmaliczi.songover.artistry.events.RepresentationEnded;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
class ArtistMembershipService implements ArtistMembership {

    private final ArtistMemberRepository artistMemberRepository;
    private final RepresentationRepository representationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void addOwner(UUID artistId, UUID accountId) {
        artistMemberRepository.save(new ArtistMember(artistId, accountId, ArtistMemberRole.OWNER));
    }

    @Override
    public void removeArtist(UUID artistId) {
        List<Representation> representations = representationRepository.findAllWithLockByArtistIdOrderById(artistId);
        representations.stream()
                .filter(Representation::isActive)
                .forEach(representation -> eventPublisher.publishEvent(new RepresentationEnded(
                        representation.getId(), artistId, representation.getManagerAccountId(), Instant.now())));
        representationRepository.deleteAll(representations);
        artistMemberRepository.deleteAllByArtistId(artistId);
    }
}
