package com.covoit.config;

import com.covoit.entity.Trajet;
import com.covoit.entity.Utilisateur;
import com.covoit.repository.TrajetRepository;
import com.covoit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final TrajetRepository trajetRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // ── Comptes de test ──────────────────────────────────────────────────

        Utilisateur admin = Utilisateur.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .nom("Thiomnane")
                .prenom("Admin")
                .email("admin@covoit.sn")
                .role("ADMIN")
                .build();

        Utilisateur awa = Utilisateur.builder()
                .username("awa")
                .password(passwordEncoder.encode("awa123"))
                .nom("Leye")
                .prenom("Awa")
                .email("awa@covoit.sn")
                .role("ETUDIANT")
                .build();

        Utilisateur cheikh = Utilisateur.builder()
                .username("cheikh")
                .password(passwordEncoder.encode("cheikh123"))
                .nom("ATYK")
                .prenom("Cheikh")
                .email("cheikh@covoit.sn")
                .role("ETUDIANT")
                .build();

        Utilisateur modou = Utilisateur.builder()
                .username("modou")
                .password(passwordEncoder.encode("modou123"))
                .nom("Diop")
                .prenom("Modou")
                .email("modou@covoit.sn")
                .role("ETUDIANT")
                .build();

        utilisateurRepository.save(admin);
        awa    = utilisateurRepository.save(awa);
        cheikh = utilisateurRepository.save(cheikh);
        utilisateurRepository.save(modou);

        // ── Trajets de test ──────────────────────────────────────────────────

        Trajet t1 = Trajet.builder()
                .villeDepart("Dakar")
                .villeArrivee("Thiès")
                .dateHeureDepart(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0))
                .placesTotal(3)
                .placesDisponibles(3)
                .prixParPlace(1500)
                .statut("OUVERT")
                .conducteur(awa)
                .build();

        Trajet t2 = Trajet.builder()
                .villeDepart("Dakar")
                .villeArrivee("Saint-Louis")
                .dateHeureDepart(LocalDateTime.now().plusDays(2).withHour(7).withMinute(30))
                .placesTotal(4)
                .placesDisponibles(4)
                .prixParPlace(2500)
                .statut("OUVERT")
                .conducteur(cheikh)
                .build();

        Trajet t3 = Trajet.builder()
                .villeDepart("Dakar")
                .villeArrivee("Ziguinchor")
                .dateHeureDepart(LocalDateTime.now().plusDays(3).withHour(6).withMinute(0))
                .placesTotal(2)
                .placesDisponibles(2)
                .prixParPlace(5000)
                .statut("OUVERT")
                .conducteur(awa)
                .build();

        trajetRepository.save(t1);
        trajetRepository.save(t2);
        trajetRepository.save(t3);

        System.out.println("\n========================================");
        System.out.println("  Campus Covoit' — Données initialisées");
        System.out.println("========================================");
        System.out.println("  Comptes de test :");
        System.out.println("    admin   / admin123  (ADMIN)");
        System.out.println("    awa     / awa123    (ETUDIANT)");
        System.out.println("    cheikh  / cheikh123 (ETUDIANT)");
        System.out.println("    modou   / modou123  (ETUDIANT)");
        System.out.println("  Swagger  : http://localhost:8080/swagger-ui.html");
        System.out.println("  H2 console: http://localhost:8080/h2-console");
        System.out.println("========================================\n");
    }
}
