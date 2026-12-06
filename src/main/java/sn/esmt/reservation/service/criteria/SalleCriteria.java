package sn.esmt.reservation.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import sn.esmt.reservation.domain.enumeration.TypeSalle;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link sn.esmt.reservation.domain.Salle} entity. This class is used
 * in {@link sn.esmt.reservation.web.rest.SalleResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /salles?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SalleCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TypeSalle
     */
    public static class TypeSalleFilter extends Filter<TypeSalle> {

        public TypeSalleFilter() {}

        public TypeSalleFilter(TypeSalleFilter filter) {
            super(filter);
        }

        @Override
        public TypeSalleFilter copy() {
            return new TypeSalleFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter code;

    private StringFilter nom;

    private StringFilter batiment;

    private IntegerFilter capacite;

    private TypeSalleFilter type;

    private BooleanFilter reservee;

    private LongFilter reservationsId;

    private Boolean distinct;

    public SalleCriteria() {}

    public SalleCriteria(SalleCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.code = other.optionalCode().map(StringFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.batiment = other.optionalBatiment().map(StringFilter::copy).orElse(null);
        this.capacite = other.optionalCapacite().map(IntegerFilter::copy).orElse(null);
        this.type = other.optionalType().map(TypeSalleFilter::copy).orElse(null);
        this.reservee = other.optionalReservee().map(BooleanFilter::copy).orElse(null);
        this.reservationsId = other.optionalReservationsId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public SalleCriteria copy() {
        return new SalleCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getCode() {
        return code;
    }

    public Optional<StringFilter> optionalCode() {
        return Optional.ofNullable(code);
    }

    public StringFilter code() {
        if (code == null) {
            setCode(new StringFilter());
        }
        return code;
    }

    public void setCode(StringFilter code) {
        this.code = code;
    }

    public StringFilter getNom() {
        return nom;
    }

    public Optional<StringFilter> optionalNom() {
        return Optional.ofNullable(nom);
    }

    public StringFilter nom() {
        if (nom == null) {
            setNom(new StringFilter());
        }
        return nom;
    }

    public void setNom(StringFilter nom) {
        this.nom = nom;
    }

    public StringFilter getBatiment() {
        return batiment;
    }

    public Optional<StringFilter> optionalBatiment() {
        return Optional.ofNullable(batiment);
    }

    public StringFilter batiment() {
        if (batiment == null) {
            setBatiment(new StringFilter());
        }
        return batiment;
    }

    public void setBatiment(StringFilter batiment) {
        this.batiment = batiment;
    }

    public IntegerFilter getCapacite() {
        return capacite;
    }

    public Optional<IntegerFilter> optionalCapacite() {
        return Optional.ofNullable(capacite);
    }

    public IntegerFilter capacite() {
        if (capacite == null) {
            setCapacite(new IntegerFilter());
        }
        return capacite;
    }

    public void setCapacite(IntegerFilter capacite) {
        this.capacite = capacite;
    }

    public TypeSalleFilter getType() {
        return type;
    }

    public Optional<TypeSalleFilter> optionalType() {
        return Optional.ofNullable(type);
    }

    public TypeSalleFilter type() {
        if (type == null) {
            setType(new TypeSalleFilter());
        }
        return type;
    }

    public void setType(TypeSalleFilter type) {
        this.type = type;
    }

    public BooleanFilter getReservee() {
        return reservee;
    }

    public Optional<BooleanFilter> optionalReservee() {
        return Optional.ofNullable(reservee);
    }

    public BooleanFilter reservee() {
        if (reservee == null) {
            setReservee(new BooleanFilter());
        }
        return reservee;
    }

    public void setReservee(BooleanFilter reservee) {
        this.reservee = reservee;
    }

    public LongFilter getReservationsId() {
        return reservationsId;
    }

    public Optional<LongFilter> optionalReservationsId() {
        return Optional.ofNullable(reservationsId);
    }

    public LongFilter reservationsId() {
        if (reservationsId == null) {
            setReservationsId(new LongFilter());
        }
        return reservationsId;
    }

    public void setReservationsId(LongFilter reservationsId) {
        this.reservationsId = reservationsId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final SalleCriteria that = (SalleCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(code, that.code) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(batiment, that.batiment) &&
            Objects.equals(capacite, that.capacite) &&
            Objects.equals(type, that.type) &&
            Objects.equals(reservee, that.reservee) &&
            Objects.equals(reservationsId, that.reservationsId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code, nom, batiment, capacite, type, reservee, reservationsId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SalleCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCode().map(f -> "code=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalBatiment().map(f -> "batiment=" + f + ", ").orElse("") +
            optionalCapacite().map(f -> "capacite=" + f + ", ").orElse("") +
            optionalType().map(f -> "type=" + f + ", ").orElse("") +
            optionalReservee().map(f -> "reservee=" + f + ", ").orElse("") +
            optionalReservationsId().map(f -> "reservationsId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
