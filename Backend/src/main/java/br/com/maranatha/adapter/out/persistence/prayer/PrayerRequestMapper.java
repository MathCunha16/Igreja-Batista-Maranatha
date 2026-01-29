package br.com.maranatha.adapter.out.persistence.prayer;

import br.com.maranatha.adapter.out.persistence.user.UserEntity; // <--- CONFIRA SE ESSE IMPORT ESTÁ CERTO
import br.com.maranatha.domain.model.PrayerRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface PrayerRequestMapper {

    @Mapping(target = "authorName", expression = "java(entity.getUser() != null ? entity.getUser().getFullName() : entity.getAuthorName())")
    @Mapping(target = "userId", source = "user.id")
    PrayerRequest toDomain(PrayerRequestEntity entity);

    @Mapping(target = "user", source = "userId", qualifiedByName = "uuidToUserEntity")
    PrayerRequestEntity toEntity(PrayerRequest prayerRequest);

    @Named("uuidToUserEntity")
    default UserEntity map(UUID userId) {
        if (userId == null) return null;
        UserEntity user = new UserEntity();
        user.setId(userId);
        return user;
    }
}