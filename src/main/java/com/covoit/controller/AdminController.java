package com.covoit.controller;

import com.covoit.dto.response.UtilisateurResponse;
import com.covoit.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Modération de la plateforme (ADMIN uniquement)")
public class AdminController {

    private final AdminService adminService;

    // GET /api/admin/utilisateurs  — ADMIN
    @GetMapping("/utilisateurs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les comptes", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<UtilisateurResponse>> getAllUtilisateurs() {
        return ResponseEntity.ok(adminService.getAllUtilisateurs());
    }

    // DELETE /api/admin/utilisateurs/{id}  — ADMIN
    @DeleteMapping("/utilisateurs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un compte", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteUtilisateur(@PathVariable Long id) {
        adminService.deleteUtilisateur(id);
        return ResponseEntity.noContent().build();
    }
}
