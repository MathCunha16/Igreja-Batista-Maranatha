package br.com.maranatha.adapter.out.persistence.email;

import br.com.maranatha.domain.model.EmailLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmailLogMapper {
    EmailLogEntity toEntity(EmailLog emailLog);

    EmailLog toDomain(EmailLogEntity emailLogEntity);
}
