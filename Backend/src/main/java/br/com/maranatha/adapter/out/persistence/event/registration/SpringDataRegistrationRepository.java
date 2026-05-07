package br.com.maranatha.adapter.out.persistence.event.registration;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataRegistrationRepository extends JpaRepository<RegistrationEntity, UUID> {

    @EntityGraph(attributePaths = {"event", "ticket", "user"})
    @Override
    @NonNull
    Optional<RegistrationEntity> findById(@NonNull UUID id);

    @EntityGraph(attributePaths = {"user"})
    Optional<RegistrationEntity> findByIdAndUser_Id(UUID id, UUID userId);

    @EntityGraph(attributePaths = {"user", "ticket"})
    Page<RegistrationEntity> findAllByEvent_Id(UUID eventId, Pageable pageable);

    @EntityGraph(attributePaths = {"event", "ticket"})
    Page<RegistrationEntity> findAllByUser_Id(UUID userId, Pageable pageable);

    boolean existsByUser_IdAndEvent_Id(UUID userId, UUID eventId);

    Optional<RegistrationEntity> findByUser_IdAndEvent_Id(UUID userId, UUID eventId);

    int countByTicket_Id(UUID ticketId);

    boolean existsByEvent_Id(UUID eventId);

    @EntityGraph(attributePaths = {"user", "ticket"})
    List<RegistrationEntity> findAllByEvent_Id(UUID eventId);

    @Query("SELECT r FROM RegistrationEntity r JOIN FETCH r.event JOIN FETCH r.ticket JOIN FETCH r.user WHERE r.id IN :ids")
    List<RegistrationEntity> findAllByIdIn(List<UUID> ids);
}
