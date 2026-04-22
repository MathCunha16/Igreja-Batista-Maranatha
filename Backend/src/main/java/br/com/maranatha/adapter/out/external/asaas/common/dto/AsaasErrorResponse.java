package br.com.maranatha.adapter.out.external.asaas.common.dto;

import java.util.List;

public record AsaasErrorResponse(
       List<AsaasErrorItem> errors
) {
}
