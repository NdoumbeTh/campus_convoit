package com.covoit.controller;

import com.covoit.dto.request.LoginRequest;
import com.covoit.dto.request.RegisterRequest;
import com.covoit.dto.response.AuthResponse;
import com.covoit.dto.response.UtilisateurResponse;
import com.covoit.entity.Utilisateur;
import com.covoit.repository.UtilisateurRepository;
import com.covoit.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription, connexion et profil")
public class AuthController {

    private final AuthService authService;
    private final UtilisateurRepository utilisateurRepository;

    @PostMapping("/register")
    @Operation(summary = "Créer un compte étudiant")
    public ResponseEntity<UtilisateurResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/moi")
    @Operation(summary = "Voir son profil", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UtilisateurResponse> moi(@AuthenticationPrincipal UserDetails userDetails) {
        Utilisateur u = utilisateurRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(authService.toResponse(u));
    }
}
