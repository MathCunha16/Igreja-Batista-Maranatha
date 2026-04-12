package br.com.maranatha.adapter.out.persistence.event;

import br.com.maranatha.domain.model.Event;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EventMapper {

    EventEntity toEntity(Event domain);

    Event toDomain(EventEntity entity);
}
