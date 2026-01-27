package br.com.maranatha.adapter.out.persistence.prayer;

import br.com.maranatha.domain.model.PrayerRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PrayerRequestMapper {

    PrayerRequest toDomain(PrayerRequestEntity prayerRequestEntity);

    PrayerRequestEntity toEntity(PrayerRequest prayerRequest);

}
