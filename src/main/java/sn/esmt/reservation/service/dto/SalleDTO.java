package sn.esmt.reservation.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.esmt.reservation.domain.enumeration.TypeSalle;

/**
 * A DTO for the {@link sn.esmt.reservation.domain.Salle} entity.
 */
@Schema(description = "Salle de classe de l'ESMT")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SalleDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 20)
    private String code;

    @NotNull
    @Size(max = 100)
    private String nom;

    @Size(max = 50)
    private String batiment;

    @Min(value = 1)
    private Integer capacite;

    private TypeSalle type;

    @NotNull
    @Schema(description = "Statut piloté par le bouton toggle Réservé / Non réservé", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean reservee;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getBatiment() {
        return batiment;
    }

    public void setBatiment(String batiment) {
        this.batiment = batiment;
    }

    public Integer getCapacite() {
        return capacite;
    }

    public void setCapacite(Integer capacite) {
        this.capacite = capacite;
    }

    public TypeSalle getType() {
        return type;
    }

    public void setType(TypeSalle type) {
        this.type = type;
    }

    public Boolean getReservee() {
        return reservee;
    }

    public void setReservee(Boolean reservee) {
        this.reservee = reservee;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SalleDTO)) {
            return false;
        }

        SalleDTO salleDTO = (SalleDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, salleDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SalleDTO{" +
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
