package br.com.maranatha.adapter.out.persistence.notice;

import org.mapstruct.Mapper;

import br.com.maranatha.domain.model.Notice;

@Mapper(componentModel = "spring")
public interface NoticeMapper {
    NoticeEntity toEntity(Notice notice);

    Notice toDomain(NoticeEntity noticeEntity);
}
