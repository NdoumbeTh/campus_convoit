package com.covoit.service;

import com.covoit.dto.response.UtilisateurResponse;
import com.covoit.entity.Utilisateur;
import com.covoit.exception.NotFoundException;
import com.covoit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final AuthService authService;

    public List<UtilisateurResponse> getAllUtilisateurs() {
        return utilisateurRepository.findAll()
                .stream()
                .map(authService::toResponse)
                .toList();
    }

    @Transactional
    public void deleteUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + id));
        utilisateurRepository.delete(utilisateur);
    }
}
