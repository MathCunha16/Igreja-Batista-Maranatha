package br.com.maranatha.adapter.out.persistence.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserEntity, UUID> {

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    Optional<UserEntity> findByAsaasCustomerId(String asaasCustomerId);

    Optional<UserEntity> findByEmail(String email);

    @Query("""
               SELECT u FROM UserEntity u
               WHERE (CAST(:term AS text) IS NULL OR :term = '' OR
                      LOWER(u.fullName) LIKE LOWER(CONCAT('%', :term, '%')) OR
                      LOWER(u.email) LIKE LOWER(CONCAT('%', :term, '%')))
               ORDER BY u.fullName ASC
            """)
    Page<UserEntity> search(@Param("term") String term, Pageable pageable);

}
