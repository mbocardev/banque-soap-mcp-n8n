package sn.esmt.reservation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.esmt.reservation.domain.ReservationTestSamples.*;
import static sn.esmt.reservation.domain.SalleTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.esmt.reservation.web.rest.TestUtil;

class SalleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Salle.class);
        Salle salle1 = getSalleSample1();
        Salle salle2 = new Salle();
        assertThat(salle1).isNotEqualTo(salle2);

        salle2.setId(salle1.getId());
        assertThat(salle1).isEqualTo(salle2);

        salle2 = getSalleSample2();
        assertThat(salle1).isNotEqualTo(salle2);
    }

    @Test
    void reservationsTest() {
        Salle salle = getSalleRandomSampleGenerator();
        Reservation reservationBack = getReservationRandomSampleGenerator();

        salle.addReservations(reservationBack);
        assertThat(salle.getReservationses()).containsOnly(reservationBack);
        assertThat(reservationBack.getSalle()).isEqualTo(salle);

        salle.removeReservations(reservationBack);
        assertThat(salle.getReservationses()).doesNotContain(reservationBack);
        assertThat(reservationBack.getSalle()).isNull();

        salle.reservationses(new HashSet<>(Set.of(reservationBack)));
        assertThat(salle.getReservationses()).containsOnly(reservationBack);
        assertThat(reservationBack.getSalle()).isEqualTo(salle);

        salle.setReservationses(new HashSet<>());
        assertThat(salle.getReservationses()).doesNotContain(reservationBack);
        assertThat(reservationBack.getSalle()).isNull();
    }
}
