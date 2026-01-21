package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.base.BaseEntity;
import br.com.maranatha.domain.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class User extends BaseEntity {

    private UUID id;
    private String fullName;
    private String email;
    private String hashedPassword;
    private String phone;
    private String cpf;
    private String asaasCustomerId;
    private UserRole role;
    private String profileImageKey;

    public User() {}


    public User(UUID id, String fullName, String email, UserRole role, String profileImageKey, String asaasCustomerId, String phone, String hashedPassword, String cpf, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.profileImageKey = profileImageKey;
        this.asaasCustomerId = asaasCustomerId;
        this.phone = phone;
        this.hashedPassword = hashedPassword;
        this.cpf = cpf;
        this.setCreatedAt(createdAt);
        this.setUpdatedAt(updatedAt);
    }

    public boolean isAdmin() {
        return UserRole.ADMIN.equals(this.role);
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public void setProfileImageKey(String profileImageKey) {
        this.profileImageKey = profileImageKey;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
