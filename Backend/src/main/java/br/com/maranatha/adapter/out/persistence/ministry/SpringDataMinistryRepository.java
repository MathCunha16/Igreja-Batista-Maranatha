package br.com.maranatha.adapter.out.persistence.ministry;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface SpringDataMinistryRepository extends JpaRepository <MinistryEntity, UUID> {

    @NonNull
    @EntityGraph(attributePaths = "members")
    @Query("SELECT m FROM MinistryEntity m JOIN m.members mem WHERE mem.id.userId = :userId")
    Page<MinistryEntity> findByMemberUserId(UUID userId, @NonNull Pageable pageable);

    @NonNull
    @EntityGraph(attributePaths = "members")
    @Override
    Page<MinistryEntity> findAll(@NonNull Pageable pageable);

    boolean existsByName(String name);

}
