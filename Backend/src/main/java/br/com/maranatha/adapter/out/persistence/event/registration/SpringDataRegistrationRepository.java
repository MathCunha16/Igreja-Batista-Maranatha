package br.com.maranatha.adapter.out.persistence.event.registration;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataRegistrationRepository extends JpaRepository<RegistrationEntity, UUID> {

    @EntityGraph(attributePaths = {"event", "ticket", "user"})
    @Override
    @NonNull
    Optional<RegistrationEntity> findById(@NonNull UUID id);

    @EntityGraph(attributePaths = {"user", "ticket"})
    Page<RegistrationEntity> findAllByEvent_Id(UUID eventId, Pageable pageable);

    @EntityGraph(attributePaths = {"event", "ticket"})
    Page<RegistrationEntity> findAllByUser_Id(UUID userId, Pageable pageable);

    boolean existsByUser_IdAndEvent_Id(UUID userId, UUID eventId);

    int countByTicket_Id(UUID ticketId);
}
