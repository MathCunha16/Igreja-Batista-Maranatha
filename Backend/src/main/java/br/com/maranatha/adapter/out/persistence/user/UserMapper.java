package br.com.maranatha.adapter.out.persistence.user;

import br.com.maranatha.domain.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserEntity toEntity(User user);

    User toDomain(UserEntity userEntity);

}
