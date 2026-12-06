package sn.esmt.reservation.service.impl.mcp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.esmt.reservation.domain.Reservation;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.repository.ReservationRepository;
import sn.esmt.reservation.repository.SalleRepository;
import sn.esmt.reservation.repository.UserRepository;

@Service
public class McpServer {

    public record SalleInfo(Long id, String code, String nom, String batiment, Integer capacite, String type, Boolean reservee) {}

    public record ReservationInfo(Long id, String salleCode, String salleNom, LocalDate jour, String email, Instant dateCreation) {}

    private final SalleRepository salleRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public McpServer(SalleRepository salleRepository, ReservationRepository reservationRepository, UserRepository userRepository) {
        this.salleRepository = salleRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @McpTool(name = "liste_salle", description = "Liste toutes les salles de classe de l'ESMT avec leur capacité et leur statut réservé ou non")
    @Transactional(readOnly = true)
    public List<SalleInfo> getListSalles() {
        return salleRepository.findAll().stream().map(McpServer::toInfo).toList();
    }

    @McpTool(name = "liste_reservations", description = "Liste toutes les réservations de salles (salle, jour, email du réservant)")
    @Transactional(readOnly = true)
    public List<ReservationInfo> getListReservations() {
        return reservationRepository.findAllWithToOneRelationships().stream().map(McpServer::toInfo).toList();
    }

    @McpTool(
        name = "reserver_salle",
        description = "Réserve une salle pour un jour donné. Échoue si la salle n'existe pas ou est déjà réservée ce jour-là."
    )
    @Transactional
    public ReservationInfo reserverSalle(
        @McpToolParam(description = "Code de la salle, par exemple A101 (voir liste_salle)", required = true) String salleCode,
        @McpToolParam(description = "Jour à réserver au format AAAA-MM-JJ, par exemple 2026-12-15", required = true) String jour,
        @McpToolParam(description = "Email de la personne qui réserve", required = true) String email
    ) {
        LocalDate date;
        try {
            date = LocalDate.parse(jour);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide '" + jour + "', format attendu AAAA-MM-JJ");
        }
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Email invalide : " + email);
        }
        Salle salle = salleRepository
            .findAll()
            .stream()
            .filter(s -> s.getCode().trim().equalsIgnoreCase(salleCode.trim()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Salle introuvable : " + salleCode));
        boolean dejaReservee = reservationRepository
            .findAllWithToOneRelationships()
            .stream()
            .anyMatch(r -> r.getSalle().getId().equals(salle.getId()) && r.getJour().equals(date));
        if (dejaReservee) {
            throw new IllegalStateException("La salle " + salle.getCode() + " est déjà réservée le " + date);
        }

        Reservation reservation = new Reservation();
        reservation.setSalle(salle);
        reservation.setJour(date);
        reservation.setEmail(email);
        reservation.setDateCreation(Instant.now());
        userRepository.findOneByEmailIgnoreCase(email).ifPresent(reservation::setUtilisateur);
        salle.setReservee(true);
        salleRepository.save(salle);
        return toInfo(reservationRepository.save(reservation));
    }

    private static SalleInfo toInfo(Salle s) {
        return new SalleInfo(
            s.getId(),
            s.getCode(),
            s.getNom(),
            s.getBatiment(),
            s.getCapacite(),
            s.getType() == null ? null : s.getType().name(),
            s.getReservee()
        );
    }

    private static ReservationInfo toInfo(Reservation r) {
        return new ReservationInfo(r.getId(), r.getSalle().getCode(), r.getSalle().getNom(), r.getJour(), r.getEmail(), r.getDateCreation());
    }
}
