package br.com.maranatha.adapter.in.web.notice;


import br.com.maranatha.adapter.in.web.notice.dto.NoticeViewResponse;
import br.com.maranatha.domain.model.Notice;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NoticeWebMapper {

    NoticeViewResponse toResponse(Notice notice);
}
