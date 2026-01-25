package br.com.maranatha.adapter.out.persistence.refreshtoken;

import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.domain.model.RefreshToken;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RefreshTokenMapper {

    @Mapping(target = "userId" , source = "user.id")
    @Mapping(target = "token", ignore = true) // Setting null because we don't want to undo the hash from db
    RefreshToken toDomain(RefreshTokenEntity refreshTokenEntity);

    @Mapping(target = "id", source = "domain.id")
    @Mapping(target = "createdAt", source = "domain.createdAt")
    @Mapping(target = "expiresAt", source = "domain.expiresAt")
    @Mapping(target = "user", source = "user") // Inject the user entity loaded
    @Mapping(target = "tokenHash", source = "tokenHash") // Inject the generated token hash
    RefreshTokenEntity toEntity(RefreshToken domain, UserEntity user, String tokenHash);
}
