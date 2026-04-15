package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationWebMapperTest {

    private final RegistrationWebMapper mapper = Mappers.getMapper(RegistrationWebMapper.class);

    @Test
    @DisplayName("Should map isCanceled as true when status is REFUNDED")
    void shouldMapRefundedAsCanceled() {
        Registration registration = new Registration();
        registration.setStatus(PaymentStatus.REFUNDED);

        RegistrationViewResponse response = mapper.toResponse(registration);

        assertTrue(response.isCanceled());
    }

    @Test
    @DisplayName("Should map isCanceled as false when status is PAID")
    void shouldMapPaidAsNotCanceled() {
        Registration registration = new Registration();
        registration.setStatus(PaymentStatus.PAID);

        RegistrationViewResponse response = mapper.toResponse(registration);

        assertFalse(response.isCanceled());
    }
}
