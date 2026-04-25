package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistrationWebMapperTest {

    private final RegistrationWebMapper mapper = Mappers.getMapper(RegistrationWebMapper.class);

    @Test
    @DisplayName("Should map refunded status")
    void shouldMapRefundedStatus() {
        Registration registration = new Registration();
        registration.setStatus(BillingStatus.REFUNDED);

        RegistrationViewResponse response = mapper.toResponse(registration);

        assertEquals(BillingStatus.REFUNDED, response.status());
    }

    @Test
    @DisplayName("Should map paid status")
    void shouldMapPaidStatus() {
        Registration registration = new Registration();
        registration.setStatus(BillingStatus.PAID);

        RegistrationViewResponse response = mapper.toResponse(registration);

        assertEquals(BillingStatus.PAID, response.status());
    }
}
