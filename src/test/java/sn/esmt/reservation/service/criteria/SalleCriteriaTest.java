package sn.esmt.reservation.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class SalleCriteriaTest {

    @Test
    void newSalleCriteriaHasAllFiltersNullTest() {
        var salleCriteria = new SalleCriteria();
        assertThat(salleCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void salleCriteriaFluentMethodsCreatesFiltersTest() {
        var salleCriteria = new SalleCriteria();

        setAllFilters(salleCriteria);

        assertThat(salleCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void salleCriteriaCopyCreatesNullFilterTest() {
        var salleCriteria = new SalleCriteria();
        var copy = salleCriteria.copy();

        assertThat(salleCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(salleCriteria)
        );
    }

    @Test
    void salleCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var salleCriteria = new SalleCriteria();
        setAllFilters(salleCriteria);

        var copy = salleCriteria.copy();

        assertThat(salleCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(copyFiltersAre(copy, (a, b) -> a == null || a instanceof Boolean ? a == b : a != b && a.equals(b))),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(salleCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var salleCriteria = new SalleCriteria();

        assertThat(salleCriteria).hasToString("SalleCriteria{}");
    }

    private static void setAllFilters(SalleCriteria salleCriteria) {
        salleCriteria.id();
        salleCriteria.code();
        salleCriteria.nom();
        salleCriteria.batiment();
        salleCriteria.capacite();
        salleCriteria.type();
        salleCriteria.reservee();
        salleCriteria.reservationsId();
        salleCriteria.distinct();
    }

    private static Condition<SalleCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getBatiment()) &&
                condition.apply(criteria.getCapacite()) &&
                condition.apply(criteria.getType()) &&
                condition.apply(criteria.getReservee()) &&
                condition.apply(criteria.getReservationsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<SalleCriteria> copyFiltersAre(SalleCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCode(), copy.getCode()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getBatiment(), copy.getBatiment()) &&
                condition.apply(criteria.getCapacite(), copy.getCapacite()) &&
                condition.apply(criteria.getType(), copy.getType()) &&
                condition.apply(criteria.getReservee(), copy.getReservee()) &&
                condition.apply(criteria.getReservationsId(), copy.getReservationsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
