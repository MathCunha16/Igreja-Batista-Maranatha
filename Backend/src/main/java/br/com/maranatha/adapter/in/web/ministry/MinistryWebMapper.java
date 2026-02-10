package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.MinistryViewResponse;
import br.com.maranatha.domain.model.Ministry;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MinistryWebMapper {

    MinistryViewResponse toViewResponse(Ministry ministry);
}
