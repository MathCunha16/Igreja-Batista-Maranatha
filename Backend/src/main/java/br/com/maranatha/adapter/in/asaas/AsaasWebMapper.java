package br.com.maranatha.adapter.in.asaas;

import br.com.maranatha.adapter.in.asaas.dto.AsaasWebhookRequest;
import br.com.maranatha.application.port.in.billing.ProcessPaymentCommand;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface AsaasWebMapper {

    @Mapping(target = "status", source = "event", qualifiedByName = "toBillingStatus")
    @Mapping(target = "externalTransactionId", source = "payment.id")
    @Mapping(target = "paymentReceiptUrl", source = "payment.transactionReceiptUrl")
    @Mapping(target = "paidAt", source = "payment.paymentDate", qualifiedByName = "toLocalDateTime")
    ProcessPaymentCommand toCommand(AsaasWebhookRequest request);

    @Named("toBillingStatus")
    default BillingStatus toBillingStatus(String event) {
        if (event == null) return null;

        return switch (event) {
            case "PAYMENT_RECEIVED", "PAYMENT_CONFIRMED" -> BillingStatus.PAID;
            case "PAYMENT_REFUNDED" -> BillingStatus.REFUNDED;
            case "PAYMENT_OVERDUE" -> BillingStatus.FAILED;
            case "PAYMENT_DELETED" -> BillingStatus.CANCELED;
            default -> BillingStatus.PENDING;
        };
    }

    @Named("toLocalDateTime")
    default LocalDateTime toLocalDateTime(LocalDate date) {
        return date != null ? date.atStartOfDay() : null;
    }
}
