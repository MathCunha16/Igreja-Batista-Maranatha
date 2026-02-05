package br.com.maranatha.adapter.out.persistence.ministry;

import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.MinistryMember;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MinistryMapper {

    MinistryEntity toEntity(Ministry ministry);

    Ministry toDomain(MinistryEntity ministryEntity);

    @Mapping(target = "id.ministryId", source = "ministryId")
    @Mapping(target = "id.userId", source = "userId")
    @Mapping(target = "ministry", ignore = true)
    MinistryMemberEntity toMemberEntity(MinistryMember member);

    @Mapping(target = "ministryId", source = "id.ministryId")
    @Mapping(target = "userId", source = "id.userId")
    MinistryMember toMemberDomain(MinistryMemberEntity memberEntity);

    @AfterMapping
    default void linkMembers(@MappingTarget MinistryEntity ministryEntity) {
        if (ministryEntity.getMembers() != null) {
            ministryEntity.getMembers().forEach(member -> member.setMinistry(ministryEntity));
        }
    }
}
