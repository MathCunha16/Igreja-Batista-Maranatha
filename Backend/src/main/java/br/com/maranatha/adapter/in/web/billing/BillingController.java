package br.com.maranatha.adapter.in.web.billing;

import br.com.maranatha.adapter.in.web.billing.dto.BillingViewResponse;
import br.com.maranatha.adapter.in.web.billing.dto.PixViewResponse;
import br.com.maranatha.application.port.in.billing.*;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import br.com.maranatha.domain.model.Billing;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billings")
public class BillingController implements BillingApi {

    private final GetBillingByIdAndRequesterIdUseCase getBillingByIdAndRequesterIdUseCase;
    private final GetPixQrCodeUseCase getPixQrCodeUseCase;
    private final GetGuestBillingByIdUseCase getGuestBillingByIdUseCase;
    private final GetGuestPixQrCodeUseCase getGuestPixQrCodeUseCase;
    private final GetAllBillingsByUserUseCase getAllBillingsByUserUseCase;
    private final DeleteBillingByIdUseCase deleteBillingByIdUseCase;
    private final BillingWebMapper billingWebMapper;

    public BillingController(
            GetBillingByIdAndRequesterIdUseCase getBillingByIdAndRequesterIdUseCase,
            GetPixQrCodeUseCase getPixQrCodeUseCase,
            GetGuestBillingByIdUseCase getGuestBillingByIdUseCase,
            GetGuestPixQrCodeUseCase getGuestPixQrCodeUseCase,
            GetAllBillingsByUserUseCase getAllBillingsByUserUseCase,
            DeleteBillingByIdUseCase deleteBillingByIdUseCase,
            BillingWebMapper billingWebMapper
    ) {
        this.getBillingByIdAndRequesterIdUseCase = getBillingByIdAndRequesterIdUseCase;
        this.getPixQrCodeUseCase = getPixQrCodeUseCase;
        this.getGuestBillingByIdUseCase = getGuestBillingByIdUseCase;
        this.getGuestPixQrCodeUseCase = getGuestPixQrCodeUseCase;
        this.getAllBillingsByUserUseCase = getAllBillingsByUserUseCase;
        this.deleteBillingByIdUseCase = deleteBillingByIdUseCase;
        this.billingWebMapper = billingWebMapper;
    }

    @Override
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BillingViewResponse> getBillingById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID requesterId = UUID.fromString(jwt.getClaimAsString("sub"));
        Billing billing = getBillingByIdAndRequesterIdUseCase.execute(id, requesterId);
        return ResponseEntity.ok(billingWebMapper.toResponse(billing));
    }

    @Override
    @GetMapping("/{id}/pix-qr-code")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PixViewResponse> getPixQrCode(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID requesterId = UUID.fromString(jwt.getClaimAsString("sub"));
        PixData pixData = getPixQrCodeUseCase.execute(id, requesterId);
        return ResponseEntity.ok(billingWebMapper.toPixResponse(pixData));
    }

    @Override
    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<BillingViewResponse>> getAllByUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        Page<Billing> billings = getAllBillingsByUserUseCase.execute(userId, page, size);
        return ResponseEntity.ok(billings.map(billingWebMapper::toResponse));
    }

    @Override
    @GetMapping("/guest/{id}")
    public ResponseEntity<BillingViewResponse> getGuestBillingById(@PathVariable UUID id) {
        Billing billing = getGuestBillingByIdUseCase.execute(id);
        return ResponseEntity.ok(billingWebMapper.toResponse(billing));
    }

    @Override
    @GetMapping("/guest/{id}/pix-qr-code")
    public ResponseEntity<PixViewResponse> getGuestPixQrCode(@PathVariable UUID id) {
        PixData pixData = getGuestPixQrCodeUseCase.execute(id);
        return ResponseEntity.ok(billingWebMapper.toPixResponse(pixData));
    }

    @DeleteMapping("/{billingId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deleteBilling(@PathVariable UUID billingId){
        deleteBillingByIdUseCase.execute(billingId);
        return ResponseEntity.noContent().build();
    }
}
