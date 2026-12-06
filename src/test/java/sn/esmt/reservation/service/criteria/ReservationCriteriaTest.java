package sn.esmt.reservation.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ReservationCriteriaTest {

    @Test
    void newReservationCriteriaHasAllFiltersNullTest() {
        var reservationCriteria = new ReservationCriteria();
        assertThat(reservationCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void reservationCriteriaFluentMethodsCreatesFiltersTest() {
        var reservationCriteria = new ReservationCriteria();

        setAllFilters(reservationCriteria);

        assertThat(reservationCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void reservationCriteriaCopyCreatesNullFilterTest() {
        var reservationCriteria = new ReservationCriteria();
        var copy = reservationCriteria.copy();

        assertThat(reservationCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(reservationCriteria)
        );
    }

    @Test
    void reservationCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var reservationCriteria = new ReservationCriteria();
        setAllFilters(reservationCriteria);

        var copy = reservationCriteria.copy();

        assertThat(reservationCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(reservationCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var reservationCriteria = new ReservationCriteria();

        assertThat(reservationCriteria).hasToString("ReservationCriteria{}");
    }

    private static void setAllFilters(ReservationCriteria reservationCriteria) {
        reservationCriteria.id();
        reservationCriteria.jour();
        reservationCriteria.email();
        reservationCriteria.dateCreation();
        reservationCriteria.salleId();
        reservationCriteria.utilisateurId();
        reservationCriteria.distinct();
    }

    private static Condition<ReservationCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getJour()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getDateCreation()) &&
                condition.apply(criteria.getSalleId()) &&
                condition.apply(criteria.getUtilisateurId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ReservationCriteria> copyFiltersAre(ReservationCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getJour(), copy.getJour()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getDateCreation(), copy.getDateCreation()) &&
                condition.apply(criteria.getSalleId(), copy.getSalleId()) &&
                condition.apply(criteria.getUtilisateurId(), copy.getUtilisateurId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
