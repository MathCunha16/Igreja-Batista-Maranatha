package br.com.maranatha.adapter.in.web.culto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ReorderSetlistRequest(
        @NotEmpty(message = "setList cannot be empty")
        @Valid
        List<SetListItemRequest> setList
) {
}
