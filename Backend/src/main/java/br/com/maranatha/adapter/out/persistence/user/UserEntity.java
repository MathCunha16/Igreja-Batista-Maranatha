package br.com.maranatha.adapter.out.persistence.user;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import br.com.maranatha.domain.model.enums.UserRole;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String hashedPassword;

    @Column(nullable = true)
    private String phone;

    @Column(nullable = true, unique = true)
    private String cpf;

    @Column(name = "asaas_customer_id", nullable = true, unique = true)
    private String asaasCustomerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @ColumnTransformer(write = "?::user_role") // Casting for postgres
    private UserRole role;

    @Column(name = "profile_image_key")
    private String profileImageKey;

    public UserEntity() {
    }

    public UserEntity(UUID id, String fullName, String email, String hashedPassword, String phone, String cpf, String asaasCustomerId, UserRole role, String profileImageKey, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.phone = phone;
        this.cpf = cpf;
        this.asaasCustomerId = asaasCustomerId;
        this.role = role;
        this.profileImageKey = profileImageKey;
        this.setCreatedAt(createdAt);
        this.setUpdatedAt(updatedAt);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getAsaasCustomerId() {
        return asaasCustomerId;
    }

    public void setAsaasCustomerId(String asaasCustomerId) {
        this.asaasCustomerId = asaasCustomerId;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getProfileImageKey() {
        return profileImageKey;
    }

    public void setProfileImageKey(String avatarUrl) {
        this.profileImageKey = avatarUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserEntity that = (UserEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
