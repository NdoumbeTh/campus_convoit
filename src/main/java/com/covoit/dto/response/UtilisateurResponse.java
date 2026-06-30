package com.covoit.dto.response;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class UtilisateurResponse {
    private Long id;
    private String username;
    private String nom;
    private String prenom;
    private String email;
    private String role;
    // NB : pas de champ password — jamais exposé
}
