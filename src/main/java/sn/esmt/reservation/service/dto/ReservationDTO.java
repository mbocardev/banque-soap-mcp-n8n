package sn.esmt.reservation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link sn.esmt.reservation.domain.Reservation} entity.
 */
@Schema(description = "Détail d'une réservation : le jour et la personne qui a réservé")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReservationDTO implements Serializable {

    private Long id;

    @NotNull
    @Schema(description = "Jour réservé", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate jour;

    @NotNull
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    @Schema(
        description = "Email saisi : doit correspondre à l'email d'un utilisateur existant",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @Schema(description = "Horodatage de la réservation")
    private Instant dateCreation;

    @NotNull
    @Schema(description = "Salle concernée par la réservation")
    private SalleDTO salle;

    @Schema(description = "Personne qui a réservé (résolue à partir de l'email)")
    private UserDTO utilisateur;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getJour() {
        return jour;
    }

    public void setJour(LocalDate jour) {
        this.jour = jour;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public SalleDTO getSalle() {
        return salle;
    }

    public void setSalle(SalleDTO salle) {
        this.salle = salle;
    }

    public UserDTO getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(UserDTO utilisateur) {
        this.utilisateur = utilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReservationDTO)) {
            return false;
        }

        ReservationDTO reservationDTO = (ReservationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, reservationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReservationDTO{" +
            "id=" + getId() +
            ", jour='" + getJour() + "'" +
            ", email='" + getEmail() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            ", salle=" + getSalle() +
            ", utilisateur=" + getUtilisateur() +
            "}";
    }
}
