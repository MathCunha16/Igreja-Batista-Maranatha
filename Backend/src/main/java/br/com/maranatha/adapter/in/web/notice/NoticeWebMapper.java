package br.com.maranatha.adapter.in.web.notice;


import br.com.maranatha.adapter.in.web.UrlMapperConfig;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeViewResponse;
import br.com.maranatha.domain.model.Notice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UrlMapperConfig.class)
public interface NoticeWebMapper {

    @Mapping(source = "isHighlighted", target = "highlighted")
    @Mapping(source = "imageKey", target = "imageKey", qualifiedByName = "fullUrl")
    NoticeViewResponse toResponse(Notice notice);
}
