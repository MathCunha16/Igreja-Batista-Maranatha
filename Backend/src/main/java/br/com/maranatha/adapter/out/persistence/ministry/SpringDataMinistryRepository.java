package br.com.maranatha.adapter.out.persistence.ministry;

import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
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

    @NonNull
    @EntityGraph(attributePaths = "members")
    @Query("SELECT m FROM MinistryEntity m WHERE m.id = :id")
    Optional<MinistryEntity> findByIdWithMembers(@Param("id") UUID id);

    @NonNull
    @Query("""
        SELECT new br.com.maranatha.application.port.in.ministry.MinistryMemberOutput(
            u.id,
            u.fullName,
            u.profileImageKey,
            mm.role,
            mm.joinedAt
        )
        FROM MinistryMemberEntity mm
        JOIN UserEntity u ON u.id = mm.id.userId
        WHERE mm.id.ministryId = :ministryId
    """)
    Page<MinistryMemberOutput> findMembersByMinistryId(
            @Param("ministryId") UUID ministryId,
            @NonNull Pageable pageable
    );

    boolean existsByName(String name);

}
