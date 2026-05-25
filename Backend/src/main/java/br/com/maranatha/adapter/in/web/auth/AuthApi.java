package br.com.maranatha.adapter.in.web.auth;

import br.com.maranatha.adapter.in.web.auth.dto.ForgotPasswordRequest;
import br.com.maranatha.adapter.in.web.auth.dto.LoginRequest;
import br.com.maranatha.adapter.in.web.auth.dto.LoginResponse;
import br.com.maranatha.adapter.in.web.auth.dto.LogoutRequest;
import br.com.maranatha.adapter.in.web.auth.dto.RefreshTokenRequest;
import br.com.maranatha.adapter.in.web.auth.dto.ResetPasswordRequest;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Authentication", description = "Endpoints for Login, Logout, and Refresh-Token")
@SuppressWarnings("unused")
public interface AuthApi {

    @Operation(summary = "Realize Login", description = "Authenticate the user, and returns tokens (JWT and REFRESH-TOKEN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success Login"),
            @ApiResponse(responseCode = "401", description = "Invalid Credentials",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<LoginResponse> login(LoginRequest request);

    @Operation(summary = "Refresh token", description = "Generates a new access token using a valid refresh-token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token updated successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh-token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<LoginResponse> refreshToken(RefreshTokenRequest request);

    @Operation(summary = "Realize Logout", description = "Invalidate the refresh token from database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Success Logout!"),
            @ApiResponse(responseCode = "401", description = "Invalid token or not sent",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<Void> logout(LogoutRequest request);

    @Operation(summary = "Request Password Recovery", description = "Generates a password recovery token and sends it to the user's email if they exist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Operation completed (returns success even if email does not exist to prevent enumeration)"),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<Void> forgotPassword(ForgotPasswordRequest request);

    @Operation(summary = "Reset Password", description = "Changes the user's password using a valid recovery token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or invalid/expired token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<Void> resetPassword(ResetPasswordRequest request);

}
