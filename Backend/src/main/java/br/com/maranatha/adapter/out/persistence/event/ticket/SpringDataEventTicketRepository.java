package br.com.maranatha.adapter.out.persistence.event.ticket;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataEventTicketRepository extends JpaRepository<EventTicketEntity, UUID> {

    Page<EventTicketEntity> findAllByEvent_Id(UUID eventId, Pageable pageable);

    Optional<EventTicketEntity> findByIdAndEvent_Id(UUID id, UUID eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ticket FROM EventTicketEntity ticket WHERE ticket.id = :id AND ticket.event.id = :eventId")
    Optional<EventTicketEntity> findByIdAndEventIdForUpdate(@Param("id") UUID id, @Param("eventId") UUID eventId);

    @Modifying
    @Query("UPDATE EventTicketEntity e SET e.active = false WHERE e.id = :id")
    void softDelete(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE EventTicketEntity e SET e.active = false WHERE e.event.id = :eventId")
    void softDeleteAllByEventId(@Param("eventId") UUID eventId);

    boolean existsByIdAndEvent_Id(UUID id, UUID eventId);

    void deleteAllByEvent_Id(UUID eventId);
}
