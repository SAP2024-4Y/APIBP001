package com.university.api.controller;

import com.university.api.dto.AuthRequest;
import com.university.api.dto.AuthResponse;
import com.university.api.dto.ErrorResponse;
import com.university.api.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Obtain a JWT token to authenticate all other API requests")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/token")
    @Operation(
        operationId = "login",
        summary = "Obtain a JWT token",
        description = """
            Authenticates with username and password and returns a signed JWT.

            Use the returned `token` value as a Bearer token in the `Authorization` header for all other requests:
            ```
            Authorization: Bearer <token>
            ```
            Tokens are valid for **24 hours** (`expiresIn` is in milliseconds).

            **Demo credentials:** `demo` / `demo-password`
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authentication successful — JWT returned",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "401", description = "Invalid username or password",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Missing or malformed request body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        String token = jwtUtil.generateToken(request.getUsername());
        return ResponseEntity.ok(new AuthResponse(token, 86400000L));
    }
}
