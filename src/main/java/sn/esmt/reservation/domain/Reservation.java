package sn.esmt.reservation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Détail d'une réservation : le jour et la personne qui a réservé
 */
@Entity
@Table(name = "reservation")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Reservation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * Jour réservé
     */
    @NotNull
    @Column(name = "jour", nullable = false)
    private LocalDate jour;

    /**
     * Email saisi : doit correspondre à l'email d'un utilisateur existant
     */
    @NotNull
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    @Column(name = "email", nullable = false)
    private String email;

    /**
     * Horodatage de la réservation
     */
    @Column(name = "date_creation")
    private Instant dateCreation;

    /**
     * Salle concernée par la réservation
     */
    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "reservationses" }, allowSetters = true)
    private Salle salle;

    /**
     * Personne qui a réservé (résolue à partir de l'email)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    private User utilisateur;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Reservation id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getJour() {
        return this.jour;
    }

    public Reservation jour(LocalDate jour) {
        this.setJour(jour);
        return this;
    }

    public void setJour(LocalDate jour) {
        this.jour = jour;
    }

    public String getEmail() {
        return this.email;
    }

    public Reservation email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Instant getDateCreation() {
        return this.dateCreation;
    }

    public Reservation dateCreation(Instant dateCreation) {
        this.setDateCreation(dateCreation);
        return this;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Salle getSalle() {
        return this.salle;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }

    public Reservation salle(Salle salle) {
        this.setSalle(salle);
        return this;
    }

    public User getUtilisateur() {
        return this.utilisateur;
    }

    public void setUtilisateur(User user) {
        this.utilisateur = user;
    }

    public Reservation utilisateur(User user) {
        this.setUtilisateur(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reservation)) {
            return false;
        }
        return getId() != null && getId().equals(((Reservation) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Reservation{" +
            "id=" + getId() +
            ", jour='" + getJour() + "'" +
            ", email='" + getEmail() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            "}";
    }
}
