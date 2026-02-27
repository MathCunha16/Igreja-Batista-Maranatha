package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.UrlMapperConfig;
import br.com.maranatha.adapter.in.web.ministry.dto.MinistryViewResponse;
import br.com.maranatha.domain.model.Ministry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UrlMapperConfig.class)
public interface MinistryWebMapper {

    @Mapping(source = "imageKey", target = "imageUrl", qualifiedByName = "fullUrl")
    MinistryViewResponse toViewResponse(Ministry ministry);
}
