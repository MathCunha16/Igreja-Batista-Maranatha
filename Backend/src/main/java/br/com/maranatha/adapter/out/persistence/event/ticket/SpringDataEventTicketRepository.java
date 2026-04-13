package br.com.maranatha.adapter.out.persistence.event.ticket;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataEventTicketRepository extends JpaRepository<EventTicketEntity, UUID> {

    Page<EventTicketEntity> findAllByEvent_Id(UUID eventId, Pageable pageable);

    Optional<EventTicketEntity> findByIdAndEvent_Id(UUID id, UUID eventId);

    @Modifying
    @Query("UPDATE EventTicketEntity e SET e.active = false WHERE e.id = :id")
    void softDelete(@Param("id") UUID id);

    boolean existsByIdAndEvent_Id(UUID id, UUID eventId);
}