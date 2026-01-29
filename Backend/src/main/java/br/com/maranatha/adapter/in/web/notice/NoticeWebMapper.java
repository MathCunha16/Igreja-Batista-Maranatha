package br.com.maranatha.adapter.in.web.notice;

import org.mapstruct.Mapper;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeView;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import br.com.maranatha.application.port.in.notice.CreateNoticeCommand;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.domain.model.Notice;

@Mapper(componentModel = "spring")
public interface NoticeWebMapper {
    
    CreateNoticeCommand toCreateCommand(CreateNoticeRequest request);

    UpdateNoticeCommand toUpdateCommand(UpdateNoticeRequest request);

    NoticeView toResponse(Notice notice);

}
