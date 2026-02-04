package br.com.maranatha.adapter.in.web.notice;


import br.com.maranatha.adapter.in.web.notice.dto.NoticeViewResponse;
import br.com.maranatha.domain.model.Notice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NoticeWebMapper {

    @Mapping(source = "isHighlighted", target = "highlighted")
    NoticeViewResponse toResponse(Notice notice);
}
