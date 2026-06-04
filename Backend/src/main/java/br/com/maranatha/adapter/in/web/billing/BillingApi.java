package br.com.maranatha.adapter.in.web.billing;

import br.com.maranatha.adapter.in.web.billing.dto.BillingViewResponse;
import br.com.maranatha.adapter.in.web.billing.dto.PixViewResponse;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Tag(name = "Billings", description = "Endpoints for managing event billing and payments")
public interface BillingApi {

    @Operation(summary = "Get billing by ID", description = "Retrieves detailed information about a specific billing. Only the owner of the registration or an admin can access this resource.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = BillingViewResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied - not the owner",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    ResponseEntity<BillingViewResponse> getBillingById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    );

    @Operation(summary = "Get Pix QR Code", description = "Retrieves the Pix QR Code (Base64 image) and Copy/Paste payload for a specific billing. Only works for billings with method 'PIX'.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pix data retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PixViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Billing method is not PIX",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied - not the owner",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External service error (Asaas)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/pix-qr-code")
    ResponseEntity<PixViewResponse> getPixQrCode(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    );

    @Operation(summary = "Get guest billing by ID", description = "Retrieves information about a billing without requiring authentication. Only works if the billing status is 'PENDING' and it is not expired.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = BillingViewResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - payment link expired or already processed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/guest/{id}")
    ResponseEntity<BillingViewResponse> getGuestBillingById(
            @PathVariable UUID id
    );

    @Operation(summary = "Get Guest Pix QR Code", description = "Retrieves the Pix QR Code and Copy/Paste payload for a specific billing without requiring authentication. Only works if status is 'PENDING' and it is not expired.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pix data retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PixViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Billing method is not PIX",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - payment link expired or already processed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External service error (Asaas)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/guest/{id}/pix-qr-code")
    ResponseEntity<PixViewResponse> getGuestPixQrCode(
            @PathVariable UUID id
    );

    @Operation(summary = "List my billings", description = "Retrieves a paginated list of billings for the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billings retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BillingViewResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/mine")
    ResponseEntity<Page<BillingViewResponse>> getAllByUser(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Delete billing by ID", description = "Deletes a billing by ID. Only admins can perform this operation.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Billing deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied - admin only",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External service error (Asaas)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{billingId}")
    ResponseEntity<Void> deleteBilling(@PathVariable UUID billingId);
}
