package sn.esmt.reservation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import sn.esmt.reservation.domain.enumeration.TypeSalle;

/**
 * Salle de classe de l'ESMT
 */
@Entity
@Table(name = "salle")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Salle implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 20)
    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @NotNull
    @Size(max = 100)
    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    @Size(max = 50)
    @Column(name = "batiment", length = 50)
    private String batiment;

    @Min(value = 1)
    @Column(name = "capacite")
    private Integer capacite;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private TypeSalle type;

    /**
     * Statut piloté par le bouton toggle Réservé / Non réservé
     */
    @NotNull
    @Column(name = "reservee", nullable = false)
    private Boolean reservee;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "salle")
    @JsonIgnoreProperties(value = { "salle", "utilisateur" }, allowSetters = true)
    private Set<Reservation> reservationses = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Salle id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public Salle code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return this.nom;
    }

    public Salle nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getBatiment() {
        return this.batiment;
    }

    public Salle batiment(String batiment) {
        this.setBatiment(batiment);
        return this;
    }

    public void setBatiment(String batiment) {
        this.batiment = batiment;
    }

    public Integer getCapacite() {
        return this.capacite;
    }

    public Salle capacite(Integer capacite) {
        this.setCapacite(capacite);
        return this;
    }

    public void setCapacite(Integer capacite) {
        this.capacite = capacite;
    }

    public TypeSalle getType() {
        return this.type;
    }

    public Salle type(TypeSalle type) {
        this.setType(type);
        return this;
    }

    public void setType(TypeSalle type) {
        this.type = type;
    }

    public Boolean getReservee() {
        return this.reservee;
    }

    public Salle reservee(Boolean reservee) {
        this.setReservee(reservee);
        return this;
    }

    public void setReservee(Boolean reservee) {
        this.reservee = reservee;
    }

    public Set<Reservation> getReservationses() {
        return this.reservationses;
    }

    public void setReservationses(Set<Reservation> reservations) {
        if (this.reservationses != null) {
            this.reservationses.forEach(i -> i.setSalle(null));
        }
        if (reservations != null) {
            reservations.forEach(i -> i.setSalle(this));
        }
        this.reservationses = reservations;
    }

    public Salle reservationses(Set<Reservation> reservations) {
        this.setReservationses(reservations);
        return this;
    }

    public Salle addReservations(Reservation reservation) {
        this.reservationses.add(reservation);
        reservation.setSalle(this);
        return this;
    }

    public Salle removeReservations(Reservation reservation) {
        this.reservationses.remove(reservation);
        reservation.setSalle(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Salle)) {
            return false;
        }
        return getId() != null && getId().equals(((Salle) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Salle{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", nom='" + getNom() + "'" +
            ", batiment='" + getBatiment() + "'" +
            ", capacite=" + getCapacite() +
            ", type='" + getType() + "'" +
            ", reservee='" + getReservee() + "'" +
            "}";
    }
}
